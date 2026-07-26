import { Injectable } from '@angular/core';
import * as SockJS from 'sockjs-client';
import { Observable, Subject } from 'rxjs';
import { Stomp } from '@stomp/stompjs';
import { AppConfig } from '../app-config';

@Injectable({
    providedIn: 'root'
})
export class WebSocketService {
    private stompClient: any;
    private isConnected: boolean = false; // Track WebSocket connection state

    private notificationSubject = new Subject<any>();
    private visitorsSubject = new Subject<any>();

    constructor() {
        this.connect();
    }

    private connect(): void {
        const apiUrl = AppConfig.apiUrl + '/ws';
        const socket = new SockJS(apiUrl); // Replace with your actual WebSocket URL
        this.stompClient = Stomp.over(socket);

        this.stompClient.connect(
            {},
            (frame: any) => {
                this.isConnected = true;
                console.log('WebSocket connected:', frame);

                // Subscribe to notifications topic
                this.stompClient.subscribe('/topic/notifications', (message: { body: string }) => {
                    if (message.body) {
                        this.notificationSubject.next(JSON.parse(message.body)); // Push to notifications
                    }
                });

                // Subscribe to updated visitors topic
                this.stompClient.subscribe('/topic/updated-visitors', (message: { body: string }) => {
                    if (message.body) {
                        this.visitorsSubject.next(JSON.parse(message.body)); // Push to updated visitors
                    }
                });
            },
            (error: any) => {
                console.error('WebSocket connection error:', error);
                this.isConnected = false;
                // Optionally, you can implement reconnection logic here
            }
        );
    }

    // Provide notifications as an observable
    getNotifications(): Observable<any> {
        return this.notificationSubject.asObservable();
    }

    // Provide updated visitors as an observable
    getUpdatedVisitors(): Observable<any> {
        return this.visitorsSubject.asObservable();
    }

    // Check if WebSocket is connected
    isWebSocketConnected(): boolean {
        return this.isConnected;
    }

    // Disconnect the WebSocket
    disconnect(): void {
        if (this.stompClient && this.isConnected) {
            this.stompClient.disconnect(() => {
                console.log('WebSocket disconnected');
                this.isConnected = false;
            });
        }
    }
}
