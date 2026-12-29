import { ref, watch } from 'vue'
import { EvenementsStatut, EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel'
import * as evenementsStatutService from '@/services/EvenementsStatutService'
import * as columnConfigService from '@/services/ColumnConfigService'
import { useLoading } from './useLoading'
import { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { PaginationData } from '@/models/api/PageResponseModel'
import { useRouter } from 'vue-router'

export const DEFAULT_LIST_VIEW_FIELDS = ['id']

/**
 * Composable to manage EvenementsStatut entities including CRUD operations,
 * search, pagination, foreign key loading, and navigation.
 */
export function useEvenementsStatuts() {
  /** List of all evenementsStatuts */
  const evenementsStatuts = ref<EvenementsStatut[]>([])

  /** Loading state management */
  const { loading, startLoading, stopLoading } = useLoading()

  /** Pagination information returned by API */
  const paginationData = ref(new PaginationData())

  /** Message for errors or notifications */
  const message = ref<string | null>(null)

  /** Vue router instance for navigation */
  const router = useRouter()

  const visibleListFields = ref<string[]>([...DEFAULT_LIST_VIEW_FIELDS])

  // On utilise une clé spécifique à l'entité pour plus de flexibilité future
  const savedLayoutMode = localStorage.getItem('layoutMode_evenementsStatut') as 'list' | 'card' | null
  const layoutMode = ref<'list' | 'card'>(savedLayoutMode || 'list')

  watch(layoutMode, (newValue) => {
    localStorage.setItem('layoutMode_evenementsStatut', newValue)
  })

  /**
   * Handles API response by updating the evenementsStatuts and pagination
   * @param data Array of EvenementsStatut returned by the API
   * @param err Optional error message
   * @param pagination Optional pagination data
   */
  const handleResponse = (
    data: EvenementsStatut[],
    err: string | undefined,
    pagination?: PaginationData,
    concatData: boolean = false,
  ) => {
    if (err) {
      message.value = err
    }
    if (concatData) {
      evenementsStatuts.value = evenementsStatuts.value.concat(data)
    } else {
      evenementsStatuts.value = data
    }
    if (pagination !== undefined) {
      paginationData.value = new PaginationData(pagination)
    }
  }

  const loadColumnConfig = async () => {
    try {
      const response = await columnConfigService.getVisibleFields('evenementsStatut', 'list')
      if (response.returnCode === 1 && response.data && response.data.length > 0) {
        visibleListFields.value = response.data
      }
    } catch (error) {
      console.warn('Impossible de charger la config des colonnes, utilisation des valeurs par défaut.', error)
    }
  }

  /** Sauvegarde la nouvelle configuration vers le serveur */
  const saveColumnConfig = async (fields: string[]) => {
    try {
      const response = await columnConfigService.updateVisibleFields('evenementsStatut', 'list', fields)
      if (response.returnCode === 1) {
        visibleListFields.value = fields
        return { success: true, error: null }
      } else {
        return { success: false, error: response.message || 'Erreur lors de la sauvegarde' }
      }
    } catch (error) {
      return { success: false, error: 'Erreur réseau lors de la sauvegarde' }
    }
  }

  // Navigation functions
  /** Navigate to evenementsStatut detail view */
  const viewEvenementsStatut = (evenementsStatut: EvenementsStatut) => {
    router.push({ name: "evenementsStatutdetailsview", params: { id: evenementsStatut.getKeyValue() } })
  }

  /** Navigate to evenementsStatut list view */
  const goToListView = () => {
    router.push({ path: "/evenementsStatuts" })
  }

  /** Navigate to evenementsStatut create form */
  const goToCreateFormView = () => {
    router.push({ path: "/evenementsStatuts/create" })
  }

  /** Navigate to evenementsStatut update form */
  const goToUpdateFormView = (evenementsStatut: EvenementsStatut) => {
    router.push({ name: "evenementsStatutupdateview", params: { id: evenementsStatut.getKeyValue() } })
  }

  /**
   * Delete a evenementsStatut by id
   * @param evenementsStatut EvenementsStatut object to delete
   */
  const deleteEvenementsStatut = async (evenementsStatut: EvenementsStatut) => {
    const result = await evenementsStatutService.remove(evenementsStatut.getKeyValue())
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  
  /**
   * Create a new evenementsStatut
   * @param evenementsStatutFormDTO EvenementsStatut object to create
   */
  const createEvenementsStatut = async (evenementsStatutFormDTO: Partial<EvenementsStatutFormDTO>) => {
    const dto = new EvenementsStatutFormDTO(evenementsStatutFormDTO)
    const evenementsStatut: Partial<EvenementsStatut> = await dto.toEntity()
    const { data, error, errors } = await evenementsStatutService.create(evenementsStatut)
    if (error) {
      message.value = error
    }
    return { data, errors }
  }
  
  
  /**
   * Update an existing evenementsStatut
   * @param evenementsStatutFormDTO EvenementsStatut object to update
   */
  const updateEvenementsStatut = async (id: number | string,evenementsStatutFormDTO: Partial<EvenementsStatutFormDTO>) => {
    const dto = new EvenementsStatutFormDTO(evenementsStatutFormDTO)
    const evenementsStatut: Partial<EvenementsStatut> = await dto.toEntity()
    const { data, error } = await evenementsStatutService.update(id, evenementsStatut)
    if (error) {
      message.value = error
    }
    return data
  }

  // API Requests
  /** Load all evenementsStatuts from the API */
  const loadEvenementsStatuts = async (
    unpagined: boolean = false,
    pagination?: PaginationRequestParameter,
    sortFields?: SortFieldParameter[],
  ): Promise<void> => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await evenementsStatutService.getAll(pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined && evenementsStatuts.value.length > 0) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementsStatutService.getAll(paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }

  /**
   * Get a single evenementsStatut by id
   * @param id EvenementsStatut ID
   */
  const getEvenementsStatutById = async (id: number | string) => {
    const result = await evenementsStatutService.getById(id)
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Search evenementsStatuts with filters, pagination, and sorting
   * @param filters Partial EvenementsStatut object containing search filters
   * @param pagination Pagination request parameters
   * @param sortFields Array of fields to sort
   */
  const searchEvenementsStatuts = async (
    unpagined: boolean = false,
    filters: Partial<EvenementsStatut>,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await evenementsStatutService.search(filters, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementsStatutService.search(filters, paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  const exportEvenementsStatutsToCsv = async (data: Partial<EvenementsStatut[]>) => {
    console.log('Exporting EvenementsStatut to CSV', data)
    await evenementsStatutService.exportCsv(data)
  }
  
  const getAllEvenementsStatutsByEvenementId = async (
    evenementId: number | string | undefined,
    unpagined: boolean = false,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await evenementsStatutService.getAllByEvenementId(evenementId, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext() && evenementsStatuts.value.length > 0) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementsStatutService.getAllByEvenementId(
          evenementId,
          paginationData.value.toParameter(),
          sortFields,
        )
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  
  /** Getter for pagination data */
  const getPaginationData = () => paginationData.value

  return {
    // state
    evenementsStatuts,
    loading,
    message,
    paginationData,
    layoutMode,

    // State & function of column configuration
    visibleListFields,
    loadColumnConfig,
    saveColumnConfig,

    // Actions
    getPaginationData,
    exportEvenementsStatutsToCsv,
    loadEvenementsStatuts,
    searchEvenementsStatuts,
    getEvenementsStatutById,
    viewEvenementsStatut,
    goToListView,
    goToCreateFormView,
    goToUpdateFormView,
    deleteEvenementsStatut,
    createEvenementsStatut,
    updateEvenementsStatut,
    getAllEvenementsStatutsByEvenementId,
    
  }
}
