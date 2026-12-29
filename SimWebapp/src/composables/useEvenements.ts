import { ref, watch } from 'vue'
import { Evenement, EvenementFormDTO } from '@/models/EvenementModel'
import * as evenementService from '@/services/EvenementService'
import * as columnConfigService from '@/services/ColumnConfigService'
import { useLoading } from './useLoading'
import { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { PaginationData } from '@/models/api/PageResponseModel'
import { useRouter } from 'vue-router'
import { EvenementsStatut, EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel'
import { InscriptionEvenement, InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel'



export const DEFAULT_LIST_VIEW_FIELDS = ['id']

/**
 * Composable to manage Evenement entities including CRUD operations,
 * search, pagination, foreign key loading, and navigation.
 */
export function useEvenements() {
  /** List of all evenements */
  const evenements = ref<Evenement[]>([])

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
  const savedLayoutMode = localStorage.getItem('layoutMode_evenement') as 'list' | 'card' | null
  const layoutMode = ref<'list' | 'card'>(savedLayoutMode || 'list')

  watch(layoutMode, (newValue) => {
    localStorage.setItem('layoutMode_evenement', newValue)
  })

  /**
   * Handles API response by updating the evenements and pagination
   * @param data Array of Evenement returned by the API
   * @param err Optional error message
   * @param pagination Optional pagination data
   */
  const handleResponse = (
    data: Evenement[],
    err: string | undefined,
    pagination?: PaginationData,
    concatData: boolean = false,
  ) => {
    if (err) {
      message.value = err
    }
    if (concatData) {
      evenements.value = evenements.value.concat(data)
    } else {
      evenements.value = data
    }
    if (pagination !== undefined) {
      paginationData.value = new PaginationData(pagination)
    }
  }

  const loadColumnConfig = async () => {
    try {
      const response = await columnConfigService.getVisibleFields('evenement', 'list')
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
      const response = await columnConfigService.updateVisibleFields('evenement', 'list', fields)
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
  /** Navigate to evenement detail view */
  const viewEvenement = (evenement: Evenement) => {
    router.push({ name: "evenementdetailsview", params: { id: evenement.getKeyValue() } })
  }

  /** Navigate to evenement list view */
  const goToListView = () => {
    router.push({ path: "/evenements" })
  }

  /** Navigate to evenement create form */
  const goToCreateFormView = () => {
    router.push({ path: "/evenements/create" })
  }

  /** Navigate to evenement update form */
  const goToUpdateFormView = (evenement: Evenement) => {
    router.push({ name: "evenementupdateview", params: { id: evenement.getKeyValue() } })
  }

  /**
   * Delete a evenement by id
   * @param evenement Evenement object to delete
   */
  const deleteEvenement = async (evenement: Evenement) => {
    const result = await evenementService.remove(evenement.getKeyValue())
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Create a new evenement
   * @param fullData Object containing evenement and his details
   */
  const createEvenement = async (fullData: { evenement: Partial<EvenementFormDTO>; evenementsStatuts: EvenementsStatutFormDTO[]; inscriptionEvenements: InscriptionEvenementFormDTO[] })=> {
    const dto = new EvenementFormDTO(fullData.evenement)
    const evenement: Partial<Evenement> = await dto.toEntity()
    const evenementsStatuts: Partial<EvenementsStatut>[] = await EvenementsStatutFormDTO.toEntities(fullData.evenementsStatuts)
    const inscriptionEvenements: Partial<InscriptionEvenement>[] = await InscriptionEvenementFormDTO.toEntities(fullData.inscriptionEvenements)
    
    const { data, error, errors } = await evenementService.create({ evenement, evenementsStatuts, inscriptionEvenements })
    if (error) {
      message.value = error
    }
    return { data, errors }
  }
  
  /**
  * Update an existing evenement with full details
  * @param id Evenement ID to update
  * @param fullData Object containing evenement and its details
  */
  const updateEvenement = async (
    id: number | string,
    fullData: {
      evenement: Partial<EvenementFormDTO>
      ; evenementsStatuts: EvenementsStatutFormDTO[]; inscriptionEvenements: InscriptionEvenementFormDTO[] 
    },
  ) => {
    const dto = new EvenementFormDTO(fullData.evenement)
    const evenement: Partial<Evenement> = await dto.toEntity()

    const evenementsStatuts: Partial<EvenementsStatut>[] = await EvenementsStatutFormDTO.toEntities(
      fullData.evenementsStatuts,
    )
    const inscriptionEvenements: Partial<InscriptionEvenement>[] = await InscriptionEvenementFormDTO.toEntities(
      fullData.inscriptionEvenements,
    )
    
    const { data, error, errors } = await evenementService.update(
    id, 
    { 
      evenement
      , evenementsStatuts
      , inscriptionEvenements
       
    }
   )
   if (error) {
    message.value = error
   }
   return { data, errors }
  }
  

  // API Requests
  /** Load all evenements from the API */
  const loadEvenements = async (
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
    } = await evenementService.getAll(pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined && evenements.value.length > 0) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementService.getAll(paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }

  /**
   * Get a single evenement by id
   * @param id Evenement ID
   */
  const getEvenementById = async (id: number | string) => {
    const result = await evenementService.getById(id)
    if (result.error) {
      message.value = result.error
    }
    return result
  }

  /**
   * Search evenements with filters, pagination, and sorting
   * @param filters Partial Evenement object containing search filters
   * @param pagination Pagination request parameters
   * @param sortFields Array of fields to sort
   */
  const searchEvenements = async (
    unpagined: boolean = false,
    filters: Partial<Evenement>,
    pagination: PaginationRequestParameter,
    sortFields: SortFieldParameter[],
  ) => {
    message.value = null
    startLoading()
    const {
      data,
      error: err,
      pagination: paginationresult,
    } = await evenementService.search(filters, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext()) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementService.search(filters, paginationData.value.toParameter(), sortFields)
        handleResponse(nextData, nextErr, nextPagination, true)
      }
    }
    stopLoading()
  }
  const exportEvenementsToCsv = async (data: Partial<Evenement[]>) => {
    console.log('Exporting Evenement to CSV', data)
    await evenementService.exportCsv(data)
  }
  
  const getAllEvenementsByVisibiliteId = async (
    visibiliteId: number | string | undefined,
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
    } = await evenementService.getAllByVisibiliteId(visibiliteId, pagination, sortFields)
    handleResponse(data, err, paginationresult)

    if (unpagined) {
      while (paginationData.value.hasNext() && evenements.value.length > 0) {
        paginationData.value.nextPage()
        const {
          data: nextData,
          error: nextErr,
          pagination: nextPagination,
        } = await evenementService.getAllByVisibiliteId(
          visibiliteId,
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
    evenements,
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
    exportEvenementsToCsv,
    loadEvenements,
    searchEvenements,
    getEvenementById,
    viewEvenement,
    goToListView,
    goToCreateFormView,
    goToUpdateFormView,
    deleteEvenement,
    createEvenement,
    updateEvenement,
    getAllEvenementsByVisibiliteId,
    
  }
}
