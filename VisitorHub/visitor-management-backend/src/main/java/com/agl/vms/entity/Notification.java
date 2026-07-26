package com.agl.vms.entity;

import com.agl.vms.enums.NotificationType;
import com.agl.vms.payload.VisitorConfirmation;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vms_notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer notificationId;
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;
    private LocalDateTime notificationDate;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "visitor_id", referencedColumnName = "visitorId")
    private VisitorConfirmation visitorConfirmation;

    public Integer getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Integer notificationId) {
        this.notificationId = notificationId;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public LocalDateTime getNotificationDate() {
        return notificationDate;
    }

    public void setNotificationDate(LocalDateTime notificationDate) {
        this.notificationDate = notificationDate;
    }

    public VisitorConfirmation getVisitorConfirmation() {
        return visitorConfirmation;
    }

    public void setVisitorConfirmation(VisitorConfirmation visitorConfirmation) {
        this.visitorConfirmation = visitorConfirmation;
    }

    public Notification() {
        super();
    }

    public Notification(Integer notificationId, NotificationType notificationType, LocalDateTime notificationDate,
                        VisitorConfirmation visitorConfirmation) {
        super();
        this.notificationId = notificationId;
        this.notificationType = notificationType;
        this.notificationDate = notificationDate;
        this.visitorConfirmation = visitorConfirmation;
    }

    @Override
    public String toString() {
        return "Notification [notificationId=" + notificationId + ", notificationDate=" + notificationDate
                + ", visitorConfirmation=" + visitorConfirmation + "]";
    }

}
