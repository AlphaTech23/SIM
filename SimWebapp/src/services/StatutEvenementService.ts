import api from '@/services/api'
import { getFilenameFromHeaders, triggerFileDownload } from "@/utils/download.ts";
import RestResponse from '@/models/api/RestResponseModel'
import { type IPageResponse } from '@/models/api/PageResponseModel'
import {
  PaginationRequestParameter,
  RequestModel,
  SortFieldParameter,
} from '@/models/api/RequestModel'
import { StatutEvenement } from '@/models/StatutEvenementModel'
import type { DataResponse, PagedDataResponse } from '@/models/api/DataResponseModel'

const restApiWithPage = api<IPageResponse<StatutEvenement>>()
const restApi = api<StatutEvenement>()
const BASE_URL = '/statutevenements'

/** Helper to wrap response data in StatutEvenement instances */
function wrapStatutEvenement(response: DataResponse<StatutEvenement> | PagedDataResponse<StatutEvenement>) {
  if (Array.isArray(response.data)) {
    response.data = response.data.map((r) => new StatutEvenement(r))
  } else if (response.data && typeof response.data === 'object') {
    response.data = new StatutEvenement(response.data)
  }
  return response
}

/** GET all with pagination */
export async function getAll(
  pagination?: PaginationRequestParameter,
  sortFields?: SortFieldParameter[],
) {
  const request = new RequestModel(BASE_URL, pagination, sortFields)
  const response = await restApiWithPage.GET(request.buildRequestUrl())
  return wrapStatutEvenement(RestResponse.handlePagedResponse<StatutEvenement>(response)) as PagedDataResponse<StatutEvenement>
}

/** POST search with pagination */
export async function search(
  data: Partial<StatutEvenement>,
  pagination?: PaginationRequestParameter,
  sortFields?: SortFieldParameter[],
) {
  const request = new RequestModel(BASE_URL + '/search', pagination, sortFields)
  const response = await restApiWithPage.POST(request.buildRequestUrl(), data)
  return wrapStatutEvenement(RestResponse.handlePagedResponse<StatutEvenement>(response)) as PagedDataResponse<StatutEvenement>
}

/** GET by ID */
export async function getById(id: number | string | undefined) {
  if (!id) throw new Error('getById: id is required')
  const response = await restApi.GET(BASE_URL + '/' + id)
  return wrapStatutEvenement(RestResponse.handleDataResponse<StatutEvenement>(response)) as DataResponse<StatutEvenement>
}

export async function create(data: Partial<StatutEvenement>) {
  const response = await restApi.POST(BASE_URL, data)
  return wrapStatutEvenement(RestResponse.handleDataResponse<StatutEvenement>(response)) as DataResponse<StatutEvenement>
}

/** PUT update */
export async function update(id: number | string | undefined, data: Partial<StatutEvenement>) {
  if (!id) throw new Error("update: id is required")
  const response = await restApi.PUT(BASE_URL + '/' + id, data)
  return wrapStatutEvenement(RestResponse.handleDataResponse<StatutEvenement>(response)) as DataResponse<StatutEvenement>
}

/** DELETE remove */
export async function remove(id: number | string | undefined) {
  if (!id) throw new Error("remove: id is required")
  const response = await restApi.DELETE(BASE_URL + '/' + id)
  return {
    success: response.returnCode === 1,
    error: response.returnCode !== 1 ? response.message : null,
  };
}
export async function exportCsv(
  statutEvenements: Partial<StatutEvenement[]>,
): Promise<{ success: boolean; error: string | null }> {
  const url = import.meta.env.VITE_APP_API_URL + BASE_URL + '/export/csv'

  try {
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(statutEvenements),
    })
    if (!response.ok) {
      const errorText = await response.text()
      console.error('CSV Export Failed - Server Error:', response.status, errorText)
      throw new Error(`CSV export failed: . Status: .`)
    }
    const blob = await response.blob()
    const contentDisposition = response.headers.get('content-disposition');
    triggerFileDownload(blob, getFilenameFromHeaders(contentDisposition, "StatutEvenement.csv"));
    return {
      success: true,
      error: null,
    }

  } catch (error) {
    console.error('Error during CSV export:', error)
    return {
      success: false,
      error: error instanceof Error ? error.message : 'An unknown error occurred during export.',
    }
  }
}

