import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';

import LoginPage from './pages/LoginPage';
import './App.css';

function App() {
  const [columns, setColumns] = useState([]);
  const [connected, setConnected] = useState(false);

  // --- NEW STATES FOR ADDING TASKS ---
  const [newTaskTitle, setNewTaskTitle] = useState("");
  const [activeColId, setActiveColId] = useState(null);

  const [users, setUsers] = useState([]);
  const [currentUser, setCurrentUser] = useState(null); // The user "Viewing" the board
  const [selectedTask, setSelectedTask] = useState(null); // For the modal
  const [token, setToken] = useState(localStorage.getItem('token') || null);

  const stompClientRef = useRef(null);

  // 1. Initial Load & WebSocket Connection
  useEffect(() => {
    if (token) {
      // Set default header
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      fetchMe();
      fetchBoard();
      // fetchUsers(); // Optional if we want to assign others
      fetchUsers(); // Keeping it to populate dropdowns
      connectWebSocket();
    } else {
      delete axios.defaults.headers.common['Authorization'];
      setConnected(false);
      setCurrentUser(null);
    }
    // Cleanup
    return () => disconnectWebSocket();
  }, [token]);

  const fetchMe = async () => {
    try {
      const res = await axios.get('/api/users/me');
      setCurrentUser(res.data);
    } catch (e) {
      console.error("Failed to fetch me", e);
      handleLogout(); // Token might be expired
    }
  };

  const handleLogout = () => {
    setToken(null);
    localStorage.removeItem('token');
    disconnectWebSocket();
  };

  const fetchUsers = async () => {
    try {
      const res = await axios.get('/api/users');
      setUsers(res.data);
      // Default to first user (Leader) if available
      if (res.data.length > 0) setCurrentUser(res.data[0]);
    } catch (error) {
      console.error("Error fetching users", error);
    }
  };

  const fetchBoard = async () => {
    try {
      // Fetching from your LOCAL Java backend
      const response = await axios.get('/api/columns');
      const sortedColumns = response.data.map(col => ({
        ...col,
        tasks: col.tasks.sort((a, b) => a.position - b.position)
      }));
      setColumns(sortedColumns);
    } catch (error) {
      console.error("Error fetching board:", error);
    }
  };

  const connectWebSocket = () => {
    const socket = new SockJS('/ws');
    const client = Stomp.over(socket);
    client.debug = () => { };

    client.connect({}, () => {
      setConnected(true);
      stompClientRef.current = client;
      client.subscribe('/topic/board/updates', () => {
        fetchBoard(); // Reload board when server broadcasts a change
      });
    }, () => setConnected(false));
  };

  const disconnectWebSocket = () => {
    if (stompClientRef.current) stompClientRef.current.disconnect();
  };

  // --- NEW: ACTIONS ---
  const handleAddTask = async (columnId) => {
    if (!newTaskTitle.trim()) return;

    try {
      await axios.post('/api/tasks', {
        title: newTaskTitle,
        description: "",
        column: { id: columnId }
      });
      // Success! Clear the input. 
      // The WebSocket will trigger the board reload automatically.
      setNewTaskTitle("");
      setActiveColId(null);
      fetchBoard(); // Immediate refresh to show the new card
    } catch (error) {
      console.error("Failed to add task", error);
    }
  };

  const handleAssignTask = async (taskId, userId) => {
    try {
      await axios.put(`/api/tasks/${taskId}/assign`, { userId });
      fetchBoard();
      setSelectedTask(prev => ({ ...prev, assignee: users.find(u => u.id === userId) }));
    } catch (e) {
      console.error("Failed to assign", e);
    }
  };

  const handleSetDeadline = async (taskId, date) => {
    try {
      await axios.put(`/api/tasks/${taskId}/deadline`, { deadline: date });
      fetchBoard();
      setSelectedTask(prev => ({ ...prev, deadline: date }));
    } catch (e) {
      console.error("Failed to set deadline", e);
    }
  };

  // --- HANDLE DRAG AND DROP ---
  const onDragEnd = (result) => {
    if (!result.destination) return;

    const { source, destination, draggableId } = result;

    // 1. Optimistic UI Update
    const newColumns = [...columns];
    const sourceColIndex = newColumns.findIndex(col => col.id.toString() === source.droppableId);
    const destColIndex = newColumns.findIndex(col => col.id.toString() === destination.droppableId);

    const sourceCol = newColumns[sourceColIndex];
    const destCol = newColumns[destColIndex];

    const [movedTask] = sourceCol.tasks.splice(source.index, 1);
    destCol.tasks.splice(destination.index, 0, movedTask);

    setColumns(newColumns);

    // 2. Send to Backend
    if (stompClientRef.current && connected) {
      const payload = {
        taskId: draggableId,
        targetColumnId: destination.droppableId,
        newPosition: destination.index + 1.0
      };
      stompClientRef.current.send("/app/board/move", {}, JSON.stringify(payload));
    }
  };

  if (!token) {
    return <LoginPage onLogin={(t) => { setToken(t); localStorage.setItem('token', t); }} />;
  }

  return (
    <div className="app-container">
      <header>
        <div className="header-left">
          <h1>SpringTask Board</h1>
          <div className={`status ${connected ? 'online' : 'offline'}`}>
            {connected ? '🟢 Live Sync' : '🔴 Connecting...'}
          </div>
        </div>

        {/* LOGOUT BUTTON */}
        <div className="user-info">
          <span>Welcome, {currentUser ? currentUser.name : 'Guest'} ({currentUser?.role})</span>
          <button className="logout-btn" onClick={handleLogout}>Logout</button>
        </div>
      </header>

      <DragDropContext onDragEnd={onDragEnd}>
        <div className="board">
          {columns.map(col => (
            <Droppable key={col.id} droppableId={col.id.toString()}>
              {(provided) => (
                <div
                  className="column"
                  ref={provided.innerRef}
                  {...provided.droppableProps}
                >
                  <h2>{col.title} <span className="count">{col.tasks.length}</span></h2>

                  <div className="task-list">
                    {col.tasks.map((task, index) => (
                      <Draggable key={task.id} draggableId={task.id.toString()} index={index}>
                        {(provided, snapshot) => (
                          <div
                            className={`task-card ${snapshot.isDragging ? 'dragging' : ''}`}
                            ref={provided.innerRef}
                            {...provided.draggableProps}
                            {...provided.dragHandleProps}
                            onClick={() => setSelectedTask(task)} // Open Modal
                          >
                            <div className="task-title">{task.title}</div>
                            <div className="task-meta">
                              {task.assignee && (
                                <span className="assignee-badge" title={task.assignee.name}>
                                  👤 {task.assignee.name.split(' ')[0]}
                                </span>
                              )}
                              {task.deadline && (
                                <span className="deadline-badge">
                                  📅 {new Date(task.deadline).toLocaleDateString()}
                                </span>
                              )}
                            </div>
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>

                  {/* --- NEW: ADD TASK FORM --- */}
                  <div className="add-task-container">
                    {col.title === "To Do" && (
                      activeColId === col.id ? (
                        <div className="add-task-form">
                          <input
                            autoFocus
                            type="text"
                            placeholder="Enter task title..."
                            value={newTaskTitle}
                            onChange={(e) => setNewTaskTitle(e.target.value)}
                            onKeyDown={(e) => {
                              if (e.key === 'Enter') handleAddTask(col.id);
                              if (e.key === 'Escape') setActiveColId(null);
                            }}
                          />
                          <div className="add-task-actions">
                            <button className="add-btn" onClick={() => handleAddTask(col.id)}>Add</button>
                            <button className="cancel-btn" onClick={() => setActiveColId(null)}>✕</button>
                          </div>
                        </div>
                      ) : (
                        <button
                          className="show-add-btn"
                          onClick={() => { setActiveColId(col.id); setNewTaskTitle(""); }}
                        >
                          + Add a Card
                        </button>
                      )
                    )}
                  </div>

                </div>
              )}
            </Droppable>
          ))}
        </div>
      </DragDropContext>

      {/* TASK DETAIL MODAL */}
      {selectedTask && (
        <div className="modal-overlay" onClick={() => setSelectedTask(null)}>
          <div className="modal-content" onClick={e => e.stopPropagation()}>
            <h2>{selectedTask.title}</h2>
            <p>ID: {selectedTask.id}</p>

            <hr />

            <div className="modal-section">
              <label>Assignee</label>
              {currentUser?.role === 'LEADER' ? (
                <select
                  value={selectedTask.assignee?.id || ""}
                  onChange={(e) => handleAssignTask(selectedTask.id, Number(e.target.value) || null)}
                >
                  <option value="">Unassigned</option>
                  {users.map(u => (
                    <option key={u.id} value={u.id}>{u.name}</option>
                  ))}
                </select>
              ) : (
                <div className="read-only-value">
                  {selectedTask.assignee ? selectedTask.assignee.name : "Unassigned"}
                </div>
              )}
            </div>

            <div className="modal-section">
              <label>Deadline</label>
              {currentUser?.role === 'LEADER' ? (
                <input
                  type="date" // Simple date picker
                  value={selectedTask.deadline ? selectedTask.deadline.split('T')[0] : ""}
                  onChange={(e) => handleSetDeadline(selectedTask.id, e.target.value ? new Date(e.target.value).toISOString() : null)}
                />
              ) : (
                <div className="read-only-value">
                  {selectedTask.deadline ? new Date(selectedTask.deadline).toLocaleDateString() : "No Deadline"}
                </div>
              )}
            </div>

            <button className="close-btn" onClick={() => setSelectedTask(null)}>Close</button>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;