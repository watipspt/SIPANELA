import api from '../api/axiosConfig.js';

export function getSatisfactionSurveys() {
	return api.get('/surveys').then((response) => response.data.surveys);
}

export function getSatisfactionSurvey(reportId) {
	return api.get(`/surveys/${encodeURIComponent(reportId)}`).then((response) => response.data);
}

export function submitSatisfactionSurvey(reportId, ratings) {
	return api.post(`/surveys/${encodeURIComponent(reportId)}`, { ratings })
		.then((response) => response.data);
}
