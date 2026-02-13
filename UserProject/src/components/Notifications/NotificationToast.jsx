import React, { useState, useEffect } from 'react';
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';
import './NotificationToast.css';

const NotificationToast = () => {
    const [notifications, setNotifications] = useState([]);

    useEffect(() => {
        const url = 'http://localhost:8083/ws-notifications';
        console.log('📡 Attempting to connect to Notification Service at:', url);
        const socket = new SockJS(url);
        const stompClient = Stomp.over(socket);

        stompClient.connect({}, () => {
            console.log('✅ Connected to Notification WebSocket');
            stompClient.subscribe('/topic/system-notifications', (message) => {
                console.log('📥 Received system notification:', message.body);
                const notification = JSON.parse(message.body);
                addNotification(notification);
            });
        }, (error) => {
            console.error('❌ Notification WebSocket Error:', error);
            // Try reconnecting after 5 seconds
            setTimeout(() => {
                console.log('🔄 Attempting to reconnect to Notification WebSocket...');
            }, 5000);
        });

        return () => {
            if (stompClient.connected) {
                stompClient.disconnect();
            }
        };
    }, []);

    const addNotification = (notif) => {
        const id = Date.now();
        setNotifications(prev => [...prev, { ...notif, id }]);

        // Auto-remove after 5 seconds
        setTimeout(() => {
            removeNotification(id);
        }, 5000);
    };

    const removeNotification = (id) => {
        setNotifications(prev => prev.filter(n => n.id !== id));
    };

    if (notifications.length === 0) return null;

    return (
        <div className="notification-toast-container">
            {notifications.map(notif => (
                <div key={notif.id} className="notification-toast">
                    <div className="notif-icon">🔔</div>
                    <div className="notif-content">
                        <div className="notif-title">{notif.title}</div>
                        <div className="notif-time">{new Date(notif.timestamp).toLocaleTimeString()}</div>
                    </div>
                    <button className="notif-close" onClick={() => removeNotification(notif.id)}>×</button>
                </div>
            ))}
        </div>
    );
};

export default NotificationToast;
