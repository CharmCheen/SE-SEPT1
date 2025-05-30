// 简单本地认证逻辑（仅演示，生产环境请用安全后端）
export interface User {
  username: string;
  password: string;
}

const STORAGE_KEY = 'zuul_users';

function getUsers(): User[] {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) return [];
  try {
    return JSON.parse(raw);
  } catch {
    return [];
  }
}

function saveUsers(users: User[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(users));
}

export function register(username: string, password: string): { success: boolean; error?: string } {
  const users = getUsers();
  if (users.find(u => u.username === username)) {
    return { success: false, error: '用户名已存在' };
  }
  users.push({ username, password });
  saveUsers(users);
  return { success: true };
}

export function login(username: string, password: string): { success: boolean; error?: string } {
  const users = getUsers();
  const user = users.find(u => u.username === username && u.password === password);
  if (!user) return { success: false, error: '用户名或密码错误' };
  localStorage.setItem('zuul_current_user', username);
  return { success: true };
}

export function getCurrentUser(): string | null {
  return localStorage.getItem('zuul_current_user');
}

export function logout() {
  localStorage.removeItem('zuul_current_user');
}
