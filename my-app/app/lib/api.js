import axios from "axios";

const BASE_URL = "https://1o1.nhu-code.com"

const api = axios.create({
  baseURL: BASE_URL,
  withCredentials: true,
});

export const postLogin = (username, password) => api.post("/login", { "username": username, "password": password});
export const postLogout = () => api.post("/logout");

export const postUser = (user) => api.post("/user", user);

export const getSession = () => api.get("/session");

export const getUser = (userID) => api.get(`/user/${userID}`);
export const updateUserProfile = (userID, changes) => api.patch(`/user/${userID}`, changes);

export const getUserResources = (userID) => api.get(`/resource/user/${userID}`);

export const getUserResourceHistory = (userID) => api.get(`/user/${userID}/history`);
export const captureView = (userId, resourceId) => api.post(`/resource/${resourceId}/viewed/${userId}`);
export const postUserResourceHistory = (userID, resourceID) => api.post(`/user/${userID}/history`, { resourceId: resourceID });

export const getResource = (resourceID) => api.get(`/resource/${resourceID}`);
export const getComments = (resourceID) => api.get(`/resource/${resourceID}/comment`);
export const postComment = (resourceID, comment) => api.post(`/resource/${resourceID}/comment`, comment);

export const postResource = (userId, resource) => api.post(`/resource`, resource);
export const patchResource = (resourceID, changes) => api.patch(`/resource/${resourceID}`, changes);
export const deleteResource = (resourceID) => api.delete(`/resource/${resourceID}`);

export const toggleLike = (resourceID, userID) => api.post(`/resource/${resourceID}/like/${userID}`);
export const getLikeCount = (resourceID) => api.get(`/resource/${resourceID}/like`);
export const getUserLikeStatus = (resourceID, userID) => api.get(`/resource/${resourceID}/like/${userID}`);

export const getTagResources = (tagName) => api.get(`/resource/tag/${tagName}`);
export const getAuthorResources = (author) => api.get(`/resource/author/${author}`);

export const getValidatedResource = (resourceID) => api.get(`/resource/${resourceID}/validate-link`);
export const postValidatedResource = (resourceID) => api.post(`/resource/${resourceID}/validate-link/toggle`);

export default api;