<template>
  <div class="w-full">
    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        Evenement /
        <span class="text-base-content/50 font-normal">{{ $t('entity.update.nav') }}</span>
      </h3>
      <GenesisButton :title="$t('button.backToListDescription')" @click="goToListView" class="btn-secondary">
        <LeftArrowIcon />
        {{ $t('button.backToList') }}
      </GenesisButton>
    </div>

    <!-- Form -->
    <div v-if="entity&& evenementsStatutLoaded&& inscriptionEvenementLoaded">
      <evenement-form
        :evenement="entity"
        :evenementsStatutsData="evenementsStatuts"
        :inscriptionEvenementsData="inscriptionEvenements"
        
        :violations="violations"
        :submit-label="$t('entity.update.submitLabel', { entity: 'Evenement' })"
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
import EvenementForm from '@/entities/evenement/EvenementForm.vue'
import AlertPopup from '@/components/popup/AlertPopup.vue'
import { useEvenements } from '@/composables/useEvenements'
import { Evenement, EvenementFormDTO } from '@/models/EvenementModel'
import { usePopup } from '@/composables/usePopup'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import { useFreezeScreenStore } from '@/stores/useFreezeScreenStore.ts'
import { useEvenementsStatuts } from '@/composables/useEvenementsStatuts'
import { EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel'
import { useInscriptionEvenements } from '@/composables/useInscriptionEvenements'
import { InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel'

import { PaginationRequestParameter } from '@/models/api/RequestModel'


const route = useRoute()
const pathId = Number(route.params.id)
const { closePopup, openPopup, visible: alertPopup } = usePopup()
const { getEvenementById, goToListView, updateEvenement, viewEvenement, message } = useEvenements()
const entity = ref<Evenement | null>(null)
const freezeStore = useFreezeScreenStore()

const { evenementsStatuts, getAllEvenementsStatutsByEvenementId } = useEvenementsStatuts();
const evenementsStatutLoaded = ref(false);
const loadEvenementsStatuts = async () => {
  try {
    await getAllEvenementsStatutsByEvenementId(pathId, true, new PaginationRequestParameter(), [])
    evenementsStatutLoaded.value = true
  } catch (error) {
    console.error('Error loading evenement with details:', error)
    evenementsStatutLoaded.value = true // Continuer même en cas d'erreur
  }
}
const { inscriptionEvenements, getAllInscriptionEvenementsByEvenementId } = useInscriptionEvenements();
const inscriptionEvenementLoaded = ref(false);
const loadInscriptionEvenements = async () => {
  try {
    await getAllInscriptionEvenementsByEvenementId(pathId, true, new PaginationRequestParameter(), [])
    inscriptionEvenementLoaded.value = true
  } catch (error) {
    console.error('Error loading evenement with details:', error)
    inscriptionEvenementLoaded.value = true // Continuer même en cas d'erreur
  }
}

const violations = ref<
  | {
    evenement: Record<string, string>
    evenementsStatuts: Record<string, string>[]
    inscriptionEvenements: Record<string, string>[]
    
    }
  | undefined
>(undefined)

const updateHandler = async (payload: {
  evenement: Partial<EvenementFormDTO>
  evenementsStatuts: EvenementsStatutFormDTO[]
  inscriptionEvenements: InscriptionEvenementFormDTO[]
  
}) => {
  freezeStore.freeze('Updating evenement ' + pathId + ' ...')
  message.value = null
  violations.value = {
    evenement: {},
    evenementsStatuts: [],
    inscriptionEvenements: [],
    
  }
  try {
    const { data, errors } = await updateEvenement(pathId, payload)

    if (errors && Object.keys(errors).length > 0) {
      // Gérer les erreurs de validation
      violations.value = errors as {
        evenement: Record<string, string>
        evenementsStatuts: Record<string, string>[]
      inscriptionEvenements: Record<string, string>[]
      
      }
    } 
    if (data && !message.value) {
      viewEvenement(data)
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
    viewEvenement(entity.value)
  }
}

onMounted(async () => {
  const result = await getEvenementById(pathId)
  if (result.data){
      entity.value = result.data
      await loadEvenementsStatuts()
      await loadInscriptionEvenements()
      
  }
  else {
    openPopup()
  }
})

</script>
<style scoped></style>
