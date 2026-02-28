/**
 * 提交相关类型定义
 */

export interface SubmissionRecord {
  id: number
  referenceId: string
  name: string
  userId: number
  itemCount: number
  format: 'EXCEL' | 'CSV'
  submittedAt: string
  jsonData: string
}

export interface SubmissionRequest {
  shoppingListId: number
  submissionName: string
  format: 'EXCEL' | 'CSV'
}

export interface SubmissionResponse {
  referenceId: string
  downloadUrl: string
}

export interface SubmissionFormat {
  EXCEL: 'EXCEL'
  CSV: 'CSV'
}
