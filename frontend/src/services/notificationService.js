import api from '../api/axiosConfig.js';

export function getNotifications() {
    return api.get('/notifications').then((response) => response.data);
}

export function markNotificationsAsRead() {
    return api.patch('/notifications/read').then((response) => response.data);
}
