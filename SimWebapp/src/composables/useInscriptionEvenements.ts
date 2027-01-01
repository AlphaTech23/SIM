import { ref, watch } from 'vue'
import { InscriptionEvenement, InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel'
import * as inscriptionEvenementService from '@/services/InscriptionEvenementService'
import * as columnConfigService from '@/services/ColumnConfigService'
import { useLoading } from './useLoading'
import { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { PaginationData } from '@/models/api/PageResponseModel'
import { useRouter } from 'vue-router'

export const DEFAULT_LIST_VIEW_FIELDS = ['id']

/**
 * Composable to manage InscriptionEvenement entities including CRUD operations,
 * search, pagination, foreign key loading, and navigation.
 */
export function useInscriptionEvenements() {
  /** List of all inscriptionEvenements */
  const inscriptionEvenements = ref<InscriptionEvenement[]>([])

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
  const savedLayoutMode = localStorage.getItem('layoutMode_inscriptionEvenement') as 'list' | 'card' | null
  const layoutMode = ref<'list' | 'card'>(savedLayoutMode || 'list')

  watch(layoutMode, (newValue) => {
    localStorage.setItem('layoutMode_inscriptionEvenement', newValue)
  })

  /**
   * Handles API response by updating the inscriptionEvenements and pagination
   * @param data Array of InscriptionEvenement returned by the API
   * @param err Optional error message
   * @param pagination Optional pagination data
   */
  const handleResponse = (
    data: InscriptionEvenement[],
    err: string | undefined,
    pagination?: PaginationData,
    concatData: boolean = false,
  ) => {
    if (err) {
      message.value = err
    }
    if (concatData) {
      inscriptionEvenements.value = inscriptionEvenements.value.concat(data)
    } else {
      inscriptionEvenements.value = data
    }
    if (pagination !== undefined) {
      paginationData.value = new PaginationData(pagination)
    }
  }

  const loadColumnConfig = async () => {
    try {
      const response = await columnConfigService.getVisibleFields('inscriptionEvenement', 'list')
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
      const response = await columnConfigService.updateVisibleFields('inscriptionEvenement', 'list', fields)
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
  /** Navigate to inscriptionEvenement detail view */
  const viewInscriptionEvenement = (inscriptionEvenement: InscriptionEvenement) => {
    router.push({ name: "inscriptionEvenementdetailsview", params: { id: inscriptionEvenement.getKeyValue() } })
  }

  /** Navigate to inscriptionEvenement list view */
  const goToListView = () => {
    router.push({ path: "/inscriptionEvenements" })
  }

  /** Navigate to inscriptionEvenement create form */
  const goToCreateFormView = () => {
    router.push({ path: "/inscriptionEvenements/create" })
  }

  /** Navigate to inscriptionEvenement update form */
  const goToUpdateFormView = (inscriptionEvenement: InscriptionEvenement) => {
    router.push({ name: "inscriptionEvenementupdateview", params: { id: inscriptionEvenement.getKeyValue() } })
  }

  /**
   * Delete a inscriptionEvenement by id
   * @param inscriptionEvenement InscriptionEvenement object to delete
   */
  const deleteInscriptionEvenement = async (inscriptionEvenement: InscriptionEvenement) => {
    const result = await inscriptionEvenementService.remove(inscriptionEvenement.getKeyValue())
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  
  /**
   * Create a new inscriptionEvenement
   * @param inscriptionEvenementFormDTO InscriptionEvenement object to create
   */
  const createInscriptionEvenement = async (inscriptionEvenementFormDTO: Partial<InscriptionEvenementFormDTO>) => {
    const dto = new InscriptionEvenementFormDTO(inscriptionEvenementFormDTO)
    const inscriptionEvenement: Partial<InscriptionEvenement> = await dto.toEntity()
    const { data, error, errors } = await inscriptionEvenementService.create(inscriptionEvenement)
    if (error) {
      message.value = error
    }
    return { data, errors }
  }
  
  
  /**
   * Update an existing inscriptionEvenement
   * @param inscriptionEvenementFormDTO InscriptionEvenement object to update
   */
  const updateInscriptionEvenement = async (id: number | string,inscriptionEvenementFormDTO: Partial<InscriptionEvenementFormDTO>) => {
    const dto = new InscriptionEvenementFormDTO(inscriptionEvenementFormDTO)
    const inscriptionEvenement: Partial<InscriptionEvenement> = await dto.toEntity()
    const { data, error } = await inscriptionEvenementService.update(id, inscriptionEvenement)
    if (error) {
      message.value = error
    }
    return data
  }

  // API Requests
  /** Load all inscriptionEvenements from the API */
  const loadInscriptionEvenements = async (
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
    } = await inscriptionEvenementService.getAll(pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined && inscriptionEvenements.value.length > 0) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await inscriptionEvenementService.getAll(paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }

  /**
   * Get a single inscriptionEvenement by id
   * @param id InscriptionEvenement ID
   */
  const getInscriptionEvenementById = async (id: number | string) => {
    const result = await inscriptionEvenementService.getById(id)
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Search inscriptionEvenements with filters, pagination, and sorting
   * @param filters Partial InscriptionEvenement object containing search filters
   * @param pagination Pagination request parameters
   * @param sortFields Array of fields to sort
   */
  const searchInscriptionEvenements = async (
    unpagined: boolean = false,
    filters: Partial<InscriptionEvenement>,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await inscriptionEvenementService.search(filters, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await inscriptionEvenementService.search(filters, paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  const exportInscriptionEvenementsToCsv = async (data: Partial<InscriptionEvenement[]>) => {
    console.log('Exporting InscriptionEvenement to CSV', data)
    await inscriptionEvenementService.exportCsv(data)
  }
  
  const getAllInscriptionEvenementsByEvenementId = async (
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
    } = await inscriptionEvenementService.getAllByEvenementId(evenementId, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext() && inscriptionEvenements.value.length > 0) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await inscriptionEvenementService.getAllByEvenementId(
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
    inscriptionEvenements,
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
    exportInscriptionEvenementsToCsv,
    loadInscriptionEvenements,
    searchInscriptionEvenements,
    getInscriptionEvenementById,
    viewInscriptionEvenement,
    goToListView,
    goToCreateFormView,
    goToUpdateFormView,
    deleteInscriptionEvenement,
    createInscriptionEvenement,
    updateInscriptionEvenement,
    getAllInscriptionEvenementsByEvenementId,
    
  }
}
