import { http } from './http'

export interface User {
  id: number
  username: string
  role: 'USER' | 'ADMIN'
}

export async function login(username: string, password: string) {
  const { data } = await http.post<User>('/auth/login', { username, password })
  return data
}

export async function fetchCurrentUser() {
  const { data } = await http.get<User>('/auth/me')
  return data
}

export async function logout() {
  await http.delete('/auth/logout')
}
