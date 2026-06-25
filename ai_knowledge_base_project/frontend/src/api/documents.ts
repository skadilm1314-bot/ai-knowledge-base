import { http } from './http'

export const statusText: Record<number, string> = {
  0: '草稿',
  1: '解析中',
  2: '已发布',
  3: '已归档',
}

export interface DocumentItem {
  id: number
  title: string
  content: string | null
  status: number
  ownerId: number
  createdAt: string
  updatedAt: string
}

export async function fetchDocuments() {
  const { data } = await http.get<DocumentItem[]>('/documents')
  return data
}

export async function createDocument(payload: { title: string; content: string }) {
  const { data } = await http.post<DocumentItem>('/documents', payload)
  return data
}

export async function updateDocumentStatus(id: number, status: number) {
  const { data } = await http.patch<DocumentItem>(`/documents/${id}/status`, { status })
  return data
}
