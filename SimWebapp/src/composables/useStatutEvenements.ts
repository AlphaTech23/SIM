import { ref, watch } from 'vue'
import { StatutEvenement, StatutEvenementFormDTO } from '@/models/StatutEvenementModel'
import * as statutEvenementService from '@/services/StatutEvenementService'
import * as columnConfigService from '@/services/ColumnConfigService'
import { useLoading } from './useLoading'
import { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { PaginationData } from '@/models/api/PageResponseModel'
import { useRouter } from 'vue-router'

export const DEFAULT_LIST_VIEW_FIELDS = ['id']

/**
 * Composable to manage StatutEvenement entities including CRUD operations,
 * search, pagination, foreign key loading, and navigation.
 */
export function useStatutEvenements() {
  /** List of all statutEvenements */
  const statutEvenements = ref<StatutEvenement[]>([])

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
  const savedLayoutMode = localStorage.getItem('layoutMode_statutEvenement') as 'list' | 'card' | null
  const layoutMode = ref<'list' | 'card'>(savedLayoutMode || 'list')

  watch(layoutMode, (newValue) => {
    localStorage.setItem('layoutMode_statutEvenement', newValue)
  })

  /**
   * Handles API response by updating the statutEvenements and pagination
   * @param data Array of StatutEvenement returned by the API
   * @param err Optional error message
   * @param pagination Optional pagination data
   */
  const handleResponse = (
    data: StatutEvenement[],
    err: string | undefined,
    pagination?: PaginationData,
    concatData: boolean = false,
  ) => {
    if (err) {
      message.value = err
    }
    if (concatData) {
      statutEvenements.value = statutEvenements.value.concat(data)
    } else {
      statutEvenements.value = data
    }
    if (pagination !== undefined) {
      paginationData.value = new PaginationData(pagination)
    }
  }

  const loadColumnConfig = async () => {
    try {
      const response = await columnConfigService.getVisibleFields('statutEvenement', 'list')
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
      const response = await columnConfigService.updateVisibleFields('statutEvenement', 'list', fields)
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
  /** Navigate to statutEvenement detail view */
  const viewStatutEvenement = (statutEvenement: StatutEvenement) => {
    router.push({ name: "statutEvenementdetailsview", params: { id: statutEvenement.getKeyValue() } })
  }

  /** Navigate to statutEvenement list view */
  const goToListView = () => {
    router.push({ path: "/statutEvenements" })
  }

  /** Navigate to statutEvenement create form */
  const goToCreateFormView = () => {
    router.push({ path: "/statutEvenements/create" })
  }

  /** Navigate to statutEvenement update form */
  const goToUpdateFormView = (statutEvenement: StatutEvenement) => {
    router.push({ name: "statutEvenementupdateview", params: { id: statutEvenement.getKeyValue() } })
  }

  /**
   * Delete a statutEvenement by id
   * @param statutEvenement StatutEvenement object to delete
   */
  const deleteStatutEvenement = async (statutEvenement: StatutEvenement) => {
    const result = await statutEvenementService.remove(statutEvenement.getKeyValue())
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  
  /**
   * Create a new statutEvenement
   * @param statutEvenementFormDTO StatutEvenement object to create
   */
  const createStatutEvenement = async (statutEvenementFormDTO: Partial<StatutEvenementFormDTO>) => {
    const dto = new StatutEvenementFormDTO(statutEvenementFormDTO)
    const statutEvenement: Partial<StatutEvenement> = await dto.toEntity()
    const { data, error, errors } = await statutEvenementService.create(statutEvenement)
    if (error) {
      message.value = error
    }
    return { data, errors }
  }
  
  
  /**
   * Update an existing statutEvenement
   * @param statutEvenementFormDTO StatutEvenement object to update
   */
  const updateStatutEvenement = async (id: number | string,statutEvenementFormDTO: Partial<StatutEvenementFormDTO>) => {
    const dto = new StatutEvenementFormDTO(statutEvenementFormDTO)
    const statutEvenement: Partial<StatutEvenement> = await dto.toEntity()
    const { data, error } = await statutEvenementService.update(id, statutEvenement)
    if (error) {
      message.value = error
    }
    return data
  }

  // API Requests
  /** Load all statutEvenements from the API */
  const loadStatutEvenements = async (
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
    } = await statutEvenementService.getAll(pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined && statutEvenements.value.length > 0) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await statutEvenementService.getAll(paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }

  /**
   * Get a single statutEvenement by id
   * @param id StatutEvenement ID
   */
  const getStatutEvenementById = async (id: number | string) => {
    const result = await statutEvenementService.getById(id)
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Search statutEvenements with filters, pagination, and sorting
   * @param filters Partial StatutEvenement object containing search filters
   * @param pagination Pagination request parameters
   * @param sortFields Array of fields to sort
   */
  const searchStatutEvenements = async (
    unpagined: boolean = false,
    filters: Partial<StatutEvenement>,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await statutEvenementService.search(filters, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await statutEvenementService.search(filters, paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  const exportStatutEvenementsToCsv = async (data: Partial<StatutEvenement[]>) => {
    console.log('Exporting StatutEvenement to CSV', data)
    await statutEvenementService.exportCsv(data)
  }
  
  /** Getter for pagination data */
  const getPaginationData = () => paginationData.value

  return {
    // state
    statutEvenements,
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
    exportStatutEvenementsToCsv,
    loadStatutEvenements,
    searchStatutEvenements,
    getStatutEvenementById,
    viewStatutEvenement,
    goToListView,
    goToCreateFormView,
    goToUpdateFormView,
    deleteStatutEvenement,
    createStatutEvenement,
    updateStatutEvenement,
  }
}
