import { ref, watch } from 'vue'
import { Visibilite, VisibiliteFormDTO } from '@/models/VisibiliteModel'
import * as visibiliteService from '@/services/VisibiliteService'
import * as columnConfigService from '@/services/ColumnConfigService'
import { useLoading } from './useLoading'
import { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { PaginationData } from '@/models/api/PageResponseModel'
import { useRouter } from 'vue-router'
import { Evenement, EvenementFormDTO } from '@/models/EvenementModel'



export const DEFAULT_LIST_VIEW_FIELDS = ['id']

/**
 * Composable to manage Visibilite entities including CRUD operations,
 * search, pagination, foreign key loading, and navigation.
 */
export function useVisibilites() {
  /** List of all visibilites */
  const visibilites = ref<Visibilite[]>([])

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
  const savedLayoutMode = localStorage.getItem('layoutMode_visibilite') as 'list' | 'card' | null
  const layoutMode = ref<'list' | 'card'>(savedLayoutMode || 'list')

  watch(layoutMode, (newValue) => {
    localStorage.setItem('layoutMode_visibilite', newValue)
  })

  /**
   * Handles API response by updating the visibilites and pagination
   * @param data Array of Visibilite returned by the API
   * @param err Optional error message
   * @param pagination Optional pagination data
   */
  const handleResponse = (
    data: Visibilite[],
    err: string | undefined,
    pagination?: PaginationData,
    concatData: boolean = false,
  ) => {
    if (err) {
      message.value = err
    }
    if (concatData) {
      visibilites.value = visibilites.value.concat(data)
    } else {
      visibilites.value = data
    }
    if (pagination !== undefined) {
      paginationData.value = new PaginationData(pagination)
    }
  }

  const loadColumnConfig = async () => {
    try {
      const response = await columnConfigService.getVisibleFields('visibilite', 'list')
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
      const response = await columnConfigService.updateVisibleFields('visibilite', 'list', fields)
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
  /** Navigate to visibilite detail view */
  const viewVisibilite = (visibilite: Visibilite) => {
    router.push({ name: "visibilitedetailsview", params: { id: visibilite.getKeyValue() } })
  }

  /** Navigate to visibilite list view */
  const goToListView = () => {
    router.push({ path: "/visibilites" })
  }

  /** Navigate to visibilite create form */
  const goToCreateFormView = () => {
    router.push({ path: "/visibilites/create" })
  }

  /** Navigate to visibilite update form */
  const goToUpdateFormView = (visibilite: Visibilite) => {
    router.push({ name: "visibiliteupdateview", params: { id: visibilite.getKeyValue() } })
  }

  /**
   * Delete a visibilite by id
   * @param visibilite Visibilite object to delete
   */
  const deleteVisibilite = async (visibilite: Visibilite) => {
    const result = await visibiliteService.remove(visibilite.getKeyValue())
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Create a new visibilite
   * @param fullData Object containing visibilite and his details
   */
  const createVisibilite = async (fullData: { visibilite: Partial<VisibiliteFormDTO>; evenements: EvenementFormDTO[] })=> {
    const dto = new VisibiliteFormDTO(fullData.visibilite)
    const visibilite: Partial<Visibilite> = await dto.toEntity()
    const evenements: Partial<Evenement>[] = await EvenementFormDTO.toEntities(fullData.evenements)
    
    const { data, error, errors } = await visibiliteService.create({ visibilite, evenements })
    if (error) {
      message.value = error
    }
    return { data, errors }
  }
  
  /**
  * Update an existing visibilite with full details
  * @param id Visibilite ID to update
  * @param fullData Object containing visibilite and its details
  */
  const updateVisibilite = async (
    id: number | string,
    fullData: {
      visibilite: Partial<VisibiliteFormDTO>
      ; evenements: EvenementFormDTO[] 
    },
  ) => {
    const dto = new VisibiliteFormDTO(fullData.visibilite)
    const visibilite: Partial<Visibilite> = await dto.toEntity()

    const evenements: Partial<Evenement>[] = await EvenementFormDTO.toEntities(
      fullData.evenements,
    )
    
    const { data, error, errors } = await visibiliteService.update(
    id, 
    { 
      visibilite
      , evenements
       
    }
   )
   if (error) {
    message.value = error
   }
   return { data, errors }
  }
  

  // API Requests
  /** Load all visibilites from the API */
  const loadVisibilites = async (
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
    } = await visibiliteService.getAll(pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined && visibilites.value.length > 0) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await visibiliteService.getAll(paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }

  /**
   * Get a single visibilite by id
   * @param id Visibilite ID
   */
  const getVisibiliteById = async (id: number | string) => {
    const result = await visibiliteService.getById(id)
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Search visibilites with filters, pagination, and sorting
   * @param filters Partial Visibilite object containing search filters
   * @param pagination Pagination request parameters
   * @param sortFields Array of fields to sort
   */
  const searchVisibilites = async (
    unpagined: boolean = false,
    filters: Partial<Visibilite>,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await visibiliteService.search(filters, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await visibiliteService.search(filters, paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  const exportVisibilitesToCsv = async (data: Partial<Visibilite[]>) => {
    console.log('Exporting Visibilite to CSV', data)
    await visibiliteService.exportCsv(data)
  }
  
  /** Getter for pagination data */
  const getPaginationData = () => paginationData.value

  return {
    // state
    visibilites,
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
    exportVisibilitesToCsv,
    loadVisibilites,
    searchVisibilites,
    getVisibiliteById,
    viewVisibilite,
    goToListView,
    goToCreateFormView,
    goToUpdateFormView,
    deleteVisibilite,
    createVisibilite,
    updateVisibilite,
  }
}
