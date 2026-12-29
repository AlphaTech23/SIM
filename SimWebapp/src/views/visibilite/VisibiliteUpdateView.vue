<template>
  <div class="w-full">
    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        Visibilite /
        <span class="text-base-content/50 font-normal">{{ $t('entity.update.nav') }}</span>
      </h3>
      <GenesisButton :title="$t('button.backToListDescription')" @click="goToListView" class="btn-secondary">
        <LeftArrowIcon />
        {{ $t('button.backToList') }}
      </GenesisButton>
    </div>

    <!-- Form -->
    <div v-if="entity&& evenementLoaded">
      <visibilite-form
        :visibilite="entity"
        :evenementsData="evenements"
        
        :violations="violations"
        :submit-label="$t('entity.update.submitLabel', { entity: 'Visibilite' })"
        @submit="updateHandler"
        @cancel="cancelHandler"
      />
    </div>

    <!-- Alert -->
    <AlertPopup
      :message="message ?? undefined"
      title="Error 500"
      :visible="alertPopup"
      @close="closePopup"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import VisibiliteForm from '@/entities/visibilite/VisibiliteForm.vue'
import AlertPopup from '@/components/popup/AlertPopup.vue'
import { useVisibilites } from '@/composables/useVisibilites'
import { Visibilite, VisibiliteFormDTO } from '@/models/VisibiliteModel'
import { usePopup } from '@/composables/usePopup'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import { useFreezeScreenStore } from '@/stores/useFreezeScreenStore.ts'
import { useEvenements } from '@/composables/useEvenements'
import { EvenementFormDTO } from '@/models/EvenementModel'

import { PaginationRequestParameter } from '@/models/api/RequestModel'


const route = useRoute()
const pathId = Number(route.params.id)
const { closePopup, openPopup, visible: alertPopup } = usePopup()
const { getVisibiliteById, goToListView, updateVisibilite, viewVisibilite, message } = useVisibilites()
const entity = ref<Visibilite | null>(null)
const freezeStore = useFreezeScreenStore()

const { evenements, getAllEvenementsByVisibiliteId } = useEvenements();
const evenementLoaded = ref(false);
const loadEvenements = async () => {
  try {
    await getAllEvenementsByVisibiliteId(pathId, true, new PaginationRequestParameter(), [])
    evenementLoaded.value = true
  } catch (error) {
    console.error('Error loading visibilite with details:', error)
    evenementLoaded.value = true // Continuer même en cas d'erreur
  }
}

const violations = ref<
  | {
    visibilite: Record<string, string>
    evenements: Record<string, string>[]
    
    }
  | undefined
>(undefined)

const updateHandler = async (payload: {
  visibilite: Partial<VisibiliteFormDTO>
  evenements: EvenementFormDTO[]
  
}) => {
  freezeStore.freeze('Updating visibilite ' + pathId + ' ...')
  message.value = null
  violations.value = {
    visibilite: {},
    evenements: [],
    
  }
  try {
    const { data, errors } = await updateVisibilite(pathId, payload)

    if (errors && Object.keys(errors).length > 0) {
      // Gérer les erreurs de validation
      violations.value = errors as {
        visibilite: Record<string, string>
        evenements: Record<string, string>[]
      
      }
    } 
    if (data && !message.value) {
      viewVisibilite(data)
    } else {
      throw new Error(String(message.value))
    }
  } catch (error: unknown) {
      console.error(error)
  } finally {
    freezeStore.unfreeze()
  }
}        


const cancelHandler = () => {
  if (entity.value){
    viewVisibilite(entity.value)
  }
}

onMounted(async () => {
  const result = await getVisibiliteById(pathId)
  if (result.data){
      entity.value = result.data
      await loadEvenements()
      
  }
  else {
    openPopup()
  }
})

</script>
<style scoped></style>
