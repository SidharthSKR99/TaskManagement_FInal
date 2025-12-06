import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import './App.css';

function App() {
  const [columns, setColumns] = useState([]);
  const [connected, setConnected] = useState(false);
  const stompClientRef = useRef(null);

  useEffect(() => {
    fetchBoard();
    connectWebSocket();
    return () => disconnectWebSocket();
  }, []);

  const fetchBoard = async () => {
    try {
      const response = await axios.get('http://localhost:8080/api/columns');
      // Sort tasks by position so they appear in correct order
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
    const socket = new SockJS('http://localhost:8080/ws');
    const client = Stomp.over(socket);
    client.debug = () => {}; 

    client.connect({}, () => {
      setConnected(true);
      stompClientRef.current = client;
      client.subscribe('/topic/board/updates', () => {
        fetchBoard(); // Reload when anyone moves anything
      });
    }, () => setConnected(false));
  };

  const disconnectWebSocket = () => {
    if (stompClientRef.current) stompClientRef.current.disconnect();
  };

  const onDragEnd = (result) => {
    if (!result.destination) return;

    const { source, destination, draggableId } = result;

    // 1. Optimistic Update (Move it on screen instantly)
    const newColumns = [...columns];
    const sourceColIndex = newColumns.findIndex(col => col.id.toString() === source.droppableId);
    const destColIndex = newColumns.findIndex(col => col.id.toString() === destination.droppableId);

    const sourceCol = newColumns[sourceColIndex];
    const destCol = newColumns[destColIndex];

    // Remove from source column
    const [movedTask] = sourceCol.tasks.splice(source.index, 1);
    // Add to destination column
    destCol.tasks.splice(destination.index, 0, movedTask);
    
    setColumns(newColumns); // Update UI immediately

    // 2. Calculate New Position (Simplified logic)
    // We just take the new index + 1. In a real app, you'd average the positions.
    const newPosition = destination.index + 1.0; 

    // 3. Send to Backend via WebSocket
    if (stompClientRef.current && connected) {
      const payload = {
        taskId: draggableId,
        targetColumnId: destination.droppableId,
        newPosition: newPosition
      };
      stompClientRef.current.send("/app/board/move", {}, JSON.stringify(payload));
    }
  };

  return (
    <div className="app-container">
      <header>
        <h1>SpringTask Board</h1>
        <div className={`status ${connected ? 'online' : 'offline'}`}>
          {connected ? '🟢 Live Sync' : '🔴 Connecting...'}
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
                          >
                            {task.title}
                          </div>
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                </div>
              )}
            </Droppable>
          ))}
        </div>
      </DragDropContext>
    </div>
  );
}

export default App;