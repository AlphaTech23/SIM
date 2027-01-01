<template>
  <div class="w-full">
    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        {{ $t('entity.nav', { entity: 'Evenement' }) }}
        <span class="text-base-content/50 font-normal">{{ $t('entity.details.nav') }}</span>
      </h3>

      <!-- Back button -->
      <GenesisButton
        :title="$t('button.backToListDescription')"
        @click="goToListView"
        class="btn-secondary"
      >
        <LeftArrowIcon />
        {{ $t('button.backToList') }}
      </GenesisButton>
    </div>
    <!-- Entity details -->
    <EvenementDetails
      v-if="entity"
      :evenement="entity"
    />

    
    <!-- Child tables tabs -->
    <div class="tabs tabs-border mt-6 w-full">
      <input
        type="radio"
        name="evenement_details_tab"
        class="tab"
        :aria-label="$t('entities.evenementsStatut.nav.title')"
        checked
      />

      <div class="tab-content border-base-300 bg-base-100 p-4">
        <EntityTable
          :entity-model="evenementsStatutEntity"
          :entity-search-fields="evenementsStatutSearchFields"
          :default-active-filters="['idevenementEvenements']"
          :searchFn="getEvenementsStatutsData"
          :getPaginationData="evenementsStatutGetPaginationData"
          :listComponent="EvenementsStatutList"
          :entities="evenementsStatuts"
          :message="evenementsStatutMessage"
          :visible-fields="evenementsStatutVisibleListFields"
          :show-filters="false"
          :edit-action="false"
          :remove-action="false"
          @update:visible-fields="handleUpdateEvenementsStatutVisibleFields"
        />
      </div>
      <input
        type="radio"
        name="evenement_details_tab"
        class="tab"
        :aria-label="$t('entities.inscriptionEvenement.nav.title')"
        
      />

      <div class="tab-content border-base-300 bg-base-100 p-4">
        <EntityTable
          :entity-model="inscriptionEvenementEntity"
          :entity-search-fields="inscriptionEvenementSearchFields"
          :default-active-filters="['idevenementEvenements']"
          :searchFn="getInscriptionEvenementsData"
          :getPaginationData="inscriptionEvenementGetPaginationData"
          :listComponent="InscriptionEvenementList"
          :entities="inscriptionEvenements"
          :message="inscriptionEvenementMessage"
          :visible-fields="inscriptionEvenementVisibleListFields"
          :show-filters="false"
          :edit-action="false"
          :remove-action="false"
          @update:visible-fields="handleUpdateInscriptionEvenementVisibleFields"
        />
      </div>
      
    </div>
    
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import EvenementDetails from '@/entities/evenement/EvenementDetails.vue'
import { useEvenements } from '@/composables/useEvenements'
import { Evenement } from '@/models/EvenementModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import EntityTable from '@/components/table/EntityTable.vue'
import type { EntitySearchField } from '@/models/EntityModel'
import type { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { useEvenementsStatuts } from '@/composables/useEvenementsStatuts'
import { EvenementsStatut } from '@/models/EvenementsStatutModel'
import EvenementsStatutList from '@/entities/evenementsStatut/EvenementsStatutList.vue'
import { useInscriptionEvenements } from '@/composables/useInscriptionEvenements'
import { InscriptionEvenement } from '@/models/InscriptionEvenementModel'
import InscriptionEvenementList from '@/entities/inscriptionEvenement/InscriptionEvenementList.vue'


const route = useRoute()
const pathId = Number(route.params.id)

const { getEvenementById, goToListView } = useEvenements()
const entity = ref<Evenement | null>(null)


const {
  evenementsStatuts,
  getAllEvenementsStatutsByEvenementId,
  message: evenementsStatutMessage,
  getPaginationData: evenementsStatutGetPaginationData,
  visibleListFields: evenementsStatutVisibleListFields,
  loadColumnConfig: loadEvenementsStatutColumnConfig,
  saveColumnConfig: saveEvenementsStatutColumnConfig,
} = useEvenementsStatuts()

const getEvenementsStatutsData = async (
  unpagined: boolean,
  filters: Record<string, unknown>,
  pagination: PaginationRequestParameter,
  sortFields: SortFieldParameter[],
) => {
  return await getAllEvenementsStatutsByEvenementId(
    pathId,
    unpagined,
    pagination,
    sortFields
  )
}

const evenementsStatutSearchFields = ref<EntitySearchField[]>(
  EvenementsStatut.getAllSearchFieldsMetadata()
)

const evenementsStatutEntity = ref<Record<string, unknown>>({
  idevenementEvenements: pathId
})

const handleUpdateEvenementsStatutVisibleFields = async (
  newFields: string[]
) => {
  const result = await saveEvenementsStatutColumnConfig(newFields)

  if (!result.success) {
    console.error(
      'Échec de la sauvegarde de la configuration des colonnes EvenementsStatut:',
      result.error
    )
  }
}
const {
  inscriptionEvenements,
  getAllInscriptionEvenementsByEvenementId,
  message: inscriptionEvenementMessage,
  getPaginationData: inscriptionEvenementGetPaginationData,
  visibleListFields: inscriptionEvenementVisibleListFields,
  loadColumnConfig: loadInscriptionEvenementColumnConfig,
  saveColumnConfig: saveInscriptionEvenementColumnConfig,
} = useInscriptionEvenements()

const getInscriptionEvenementsData = async (
  unpagined: boolean,
  filters: Record<string, unknown>,
  pagination: PaginationRequestParameter,
  sortFields: SortFieldParameter[],
) => {
  return await getAllInscriptionEvenementsByEvenementId(
    pathId,
    unpagined,
    pagination,
    sortFields
  )
}

const inscriptionEvenementSearchFields = ref<EntitySearchField[]>(
  InscriptionEvenement.getAllSearchFieldsMetadata()
)

const inscriptionEvenementEntity = ref<Record<string, unknown>>({
  idevenementEvenements: pathId
})

const handleUpdateInscriptionEvenementVisibleFields = async (
  newFields: string[]
) => {
  const result = await saveInscriptionEvenementColumnConfig(newFields)

  if (!result.success) {
    console.error(
      'Échec de la sauvegarde de la configuration des colonnes InscriptionEvenement:',
      result.error
    )
  }
}



onMounted(async () => {
  const result = await getEvenementById(pathId)
  entity.value = result.data || null

  
  await Promise.all([
    loadEvenementsStatutColumnConfig(),
    loadInscriptionEvenementColumnConfig(),
    
  ])
  
})

</script>
<style scoped></style>
