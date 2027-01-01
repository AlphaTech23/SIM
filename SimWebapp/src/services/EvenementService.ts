import api from '@/services/api'
import { getFilenameFromHeaders, triggerFileDownload } from "@/utils/download.ts";
import RestResponse from '@/models/api/RestResponseModel'
import { type IPageResponse } from '@/models/api/PageResponseModel'
import {
  PaginationRequestParameter,
  RequestModel,
  SortFieldParameter,
} from '@/models/api/RequestModel'
import { Evenement } from '@/models/EvenementModel'
import type { DataResponse, PagedDataResponse } from '@/models/api/DataResponseModel'
import type { EvenementsStatut } from '@/models/EvenementsStatutModel'
import type { InscriptionEvenement } from '@/models/InscriptionEvenementModel'


const restApiWithPage = api<IPageResponse<Evenement>>()
const restApi = api<Evenement>()
const BASE_URL = '/evenements'

/** Helper to wrap response data in Evenement instances */
function wrapEvenement(response: DataResponse<Evenement> | PagedDataResponse<Evenement>) {
  if (Array.isArray(response.data)) {
    response.data = response.data.map((r) => new Evenement(r))
  } else if (response.data && typeof response.data === 'object') {
    response.data = new Evenement(response.data)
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
  return wrapEvenement(RestResponse.handlePagedResponse<Evenement>(response)) as PagedDataResponse<Evenement>
}

/** POST search with pagination */
export async function search(
  data: Partial<Evenement>,
  pagination?: PaginationRequestParameter,
  sortFields?: SortFieldParameter[],
) {
  const request = new RequestModel(BASE_URL + '/search', pagination, sortFields)
  const response = await restApiWithPage.POST(request.buildRequestUrl(), data)
  return wrapEvenement(RestResponse.handlePagedResponse<Evenement>(response)) as PagedDataResponse<Evenement>
}

/** GET by ID */
export async function getById(id: number | string | undefined) {
  if (!id) throw new Error('getById: id is required')
  const response = await restApi.GET(BASE_URL + '/' + id)
  return wrapEvenement(RestResponse.handleDataResponse<Evenement>(response)) as DataResponse<Evenement>
}


/** POST create */
export async function create(data: { evenement: Partial<Evenement>; evenementsStatuts: Partial<EvenementsStatut>[]; inscriptionEvenements: Partial<InscriptionEvenement>[] }) {
  const response = await restApi.POST(BASE_URL, data)
  return wrapEvenement(RestResponse.handleDataResponse<Evenement>(response)) as DataResponse<Evenement>
}


/** PUT update */
export async function update(
  id: number | string | undefined,
  data: {
    evenement: Partial<Evenement>
    evenementsStatuts: Partial<EvenementsStatut>[]
    inscriptionEvenements: Partial<InscriptionEvenement>[]

  }
) {
  if (!id) throw new Error('update: id is required')
  const response = await restApi.PUT(BASE_URL + '/' + id, data)
  return wrapEvenement(RestResponse.handleDataResponse<Evenement>(response)) as DataResponse<Evenement>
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
  evenements: Partial<Evenement[]>,
): Promise<{ success: boolean; error: string | null }> {
  const url = import.meta.env.VITE_APP_API_URL + BASE_URL + '/export/csv'

  try {
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(evenements),
    })
    if (!response.ok) {
      const errorText = await response.text()
      console.error('CSV Export Failed - Server Error:', response.status, errorText)
      throw new Error(`CSV export failed: . Status: .`)
    }
    const blob = await response.blob()
    const contentDisposition = response.headers.get('content-disposition');
    triggerFileDownload(blob, getFilenameFromHeaders(contentDisposition, "Evenement.csv"));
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
export async function getAllByVisibiliteId(
  id: number | string | undefined,
  pagination?: PaginationRequestParameter,
  sortFields?: SortFieldParameter[],
) {
  if (!id) throw new Error('getAllByVisibiliteId: id of visibilite is required')
  const request = new RequestModel('/visibilites/' + id + BASE_URL, pagination, sortFields)
  const response = await restApiWithPage.GET(request.buildRequestUrl())
  return wrapEvenement(
    RestResponse.handlePagedResponse<Evenement>(response),
  ) as PagedDataResponse<Evenement>
}

