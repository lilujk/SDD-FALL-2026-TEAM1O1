// Design pattern - Facade: This file provides a simpler interface to the more complex axios
// 	subsystem. To call an API endpoint, all client code needs to do is invoke one of these
// 	methods.
import axios from "axios";

const BASE_URL = "https://1o1.nhu-code.com"

const api = axios.create({
  baseURL: BASE_URL,
  withCredentials: true,
});

// USER AUTHENTICATION ROUTES
export const postLogin = (username, password) => api.post("/login", { "username": username, "password": password});
export const postLogout = () => api.post("/logout");
export const postUser = (user) => api.post("/user", user);
export const getSession = () => api.get("/session");

// USER PROFILE ROUTES
export const getUser = (userID) => api.get(`/user/${userID}`);
export const updateUserProfile = (userID, changes) => api.patch(`/user/${userID}`, changes);

// USER SAVED RESOURCES ROUTES
export const getUserFolders = (userID) => api.get(`/user/${userID}/folder`);
export const addResourceToFolder = (userID, folderID, resourceID) => api.post(`/resource/${resourceID}/save/${userID}/${folderID}`);
export const getResourceFolderStatus = (userID, resourceID) => api.get(`/resource/${resourceID}/save/${userID}`);
export const getUserFolderContents = (userID, folderNumber) => api.get(`/user/${userID}/folder/${folderNumber}`);
export const postUserFolder = (userID, folder) => api.post(`/user/${userID}/folder`, folder);

// USER SHARED RESOURCES ROUTES
export const getUserResources = (userID) => api.get(`/resource/user/${userID}`);

// USER RESOURCE HISTORY ROUTES
export const getUserResourceHistory = (userID) => api.get(`/user/${userID}/history`);
export const captureView = (userId, resourceId) => api.post(`/resource/${resourceId}/viewed/${userId}`);

// RESOURCE ROUTES
export const getResource = (resourceID) => api.get(`/resource/${resourceID}`);
export const postResource = (userId, resource) => api.post(`/resource`, resource);
export const patchResource = (resourceID, changes) => api.patch(`/resource/${resourceID}`, changes);
export const deleteResource = (resourceID) => api.delete(`/resource/${resourceID}`);

// COMMENT ROUTES
export const getComments = (resourceID) => api.get(`/resource/${resourceID}/comment`);
export const postComment = (resourceID, comment) => api.post(`/resource/${resourceID}/comment`, comment);

// RESOURCE LIKE ROUTES
export const toggleLike = (resourceID, userID) => api.post(`/resource/${resourceID}/like/${userID}`);
export const getLikeCount = (resourceID) => api.get(`/resource/${resourceID}/like`);
export const getUserLikeStatus = (resourceID, userID) => api.get(`/resource/${resourceID}/like/${userID}`);

// COMMENT LIKE ROUTES
export const toggleCommentLike = (resourceID, commentID, userID) => api.post(`/resource/${resourceID}/comment/${commentID}/like/${userID}`);
export const getCommentLikeCount = (resourceID, commentID) => api.get(`/resource/${resourceID}/comment/${commentID}/like`);
export const getUserCommentLikeStatus = (resourceID, commentID, userID) => api.get(`/resource/${resourceID}/comment/${commentID}/like/${userID}`);

// RESOURCE TAG ROUTES
export const getTag = (tagID) => api.get(`/tag/${tagID}`);

// SEARCH ROUTES
export const getResourceSearch = (activeQuery) => api.post(`/resource/search`, activeQuery);
export const getTagResources = (tagName) => api.get(`/resource/tag/${tagName}`);
export const getAuthorResources = (author) => api.get(`/resource/author/${author}`);
export const getSearchResources = () => api.get(`/resource/ids`);

// RESOURCE LINK CHECK ROUTES
export const getValidatedResource = (resourceID) => api.get(`/resource/${resourceID}/validate-link`);
export const postValidatedResource = (resourceID) => api.post(`/resource/${resourceID}/validate-link/toggle`);

export default api;