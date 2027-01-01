<template>
  <div class="w-full">
    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        {{ $t('entity.nav', { entity: 'Visibilite' }) }}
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
    <VisibiliteDetails
      v-if="entity"
      :visibilite="entity"
    />

    
    <!-- Child tables tabs -->
    <div class="tabs tabs-border mt-6 w-full">
      <input
        type="radio"
        name="visibilite_details_tab"
        class="tab"
        :aria-label="$t('entities.evenement.nav.title')"
        checked
      />

      <div class="tab-content border-base-300 bg-base-100 p-4">
        <EntityTable
          :entity-model="evenementEntity"
          :entity-search-fields="evenementSearchFields"
          :default-active-filters="['idvisibiliteVisibilites']"
          :searchFn="getEvenementsData"
          :getPaginationData="evenementGetPaginationData"
          :listComponent="EvenementList"
          :entities="evenements"
          :message="evenementMessage"
          :visible-fields="evenementVisibleListFields"
          :show-filters="false"
          :edit-action="false"
          :remove-action="false"
          @update:visible-fields="handleUpdateEvenementVisibleFields"
        />
      </div>
      
    </div>
    
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import VisibiliteDetails from '@/entities/visibilite/VisibiliteDetails.vue'
import { useVisibilites } from '@/composables/useVisibilites'
import { Visibilite } from '@/models/VisibiliteModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import EntityTable from '@/components/table/EntityTable.vue'
import type { EntitySearchField } from '@/models/EntityModel'
import type { PaginationRequestParameter, SortFieldParameter } from '@/models/api/RequestModel'
import { useEvenements } from '@/composables/useEvenements'
import { Evenement } from '@/models/EvenementModel'
import EvenementList from '@/entities/evenement/EvenementList.vue'


const route = useRoute()
const pathId = Number(route.params.id)

const { getVisibiliteById, goToListView } = useVisibilites()
const entity = ref<Visibilite | null>(null)


const {
  evenements,
  getAllEvenementsByVisibiliteId,
  message: evenementMessage,
  getPaginationData: evenementGetPaginationData,
  visibleListFields: evenementVisibleListFields,
  loadColumnConfig: loadEvenementColumnConfig,
  saveColumnConfig: saveEvenementColumnConfig,
} = useEvenements()

const getEvenementsData = async (
  unpagined: boolean,
  filters: Record<string, unknown>,
  pagination: PaginationRequestParameter,
  sortFields: SortFieldParameter[],
) => {
  return await getAllEvenementsByVisibiliteId(
    pathId,
    unpagined,
    pagination,
    sortFields
  )
}

const evenementSearchFields = ref<EntitySearchField[]>(
  Evenement.getAllSearchFieldsMetadata()
)

const evenementEntity = ref<Record<string, unknown>>({
  idvisibiliteVisibilites: pathId
})

const handleUpdateEvenementVisibleFields = async (
  newFields: string[]
) => {
  const result = await saveEvenementColumnConfig(newFields)

  if (!result.success) {
    console.error(
      'Échec de la sauvegarde de la configuration des colonnes Evenement:',
      result.error
    )
  }
}



onMounted(async () => {
  const result = await getVisibiliteById(pathId)
  entity.value = result.data || null

  
  await Promise.all([
    loadEvenementColumnConfig(),
    
  ])
  
})

</script>
<style scoped></style>
