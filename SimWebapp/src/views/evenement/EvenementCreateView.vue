<template>
  <div class="w-full">
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        {{ $t('entity.nav', { entity: 'Evenement' }) }}
        <span class="text-base-content/50 font-normal">{{ $t('entity.create.nav') }}</span>
      </h3>
      <GenesisButton
        :title="$t('button.backToListDescription')"
        @click="goToListView"
        class="btn-secondary"
      >
        <LeftArrowIcon />
        {{ $t('button.backToList') }}
      </GenesisButton>
    </div>

    <evenement-form
      :submit-label="$t('entity.create.submitLabel', { entity: 'Evenement' })"
      :evenementsStatutsData="initialEvenementsStatuts"
      :inscriptionEvenementsData="initialInscriptionEvenements"
      
      :violations="violations"
      @submit="createHandler"
      @cancel="goToListView"
    />

    <AlertPopup
      :message="message ?? undefined"
      title="Error"
      :visible="alertPopup"
      @close="closePopup"
    />
  </div>
</template>

<script setup lang="ts">
import EvenementForm from '@/entities/evenement/EvenementForm.vue'
import AlertPopup from '@/components/popup/AlertPopup.vue'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import { EvenementFormDTO } from '@/models/EvenementModel'
import { useEvenements } from '@/composables/useEvenements'
import { usePopup } from '@/composables/usePopup'
import { useFreezeScreenStore } from '@/stores/useFreezeScreenStore'
import { ref } from 'vue'
import type { EvenementsStatut, EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel'
import type { InscriptionEvenement, InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel'


const { createEvenement, goToListView, message, viewEvenement } = useEvenements()
const { openPopup, closePopup, visible: alertPopup } = usePopup()
const freezeStore = useFreezeScreenStore()
const violations = ref<
  | {
    evenement: Record<string, string>
    evenementsStatuts: Record<string, string>[]
    inscriptionEvenements: Record<string, string>[]
    
    }
  | undefined
>(undefined)
const initialEvenementsStatuts = ref<EvenementsStatut[]>([])
const initialInscriptionEvenements = ref<InscriptionEvenement[]>([])


const createHandler = async (payload: {
  evenement: Partial<EvenementFormDTO>
  evenementsStatuts: EvenementsStatutFormDTO[]
  inscriptionEvenements: InscriptionEvenementFormDTO[]
  
}) => {
  freezeStore.freeze('Creating a new Evenement ...')
  violations.value = undefined
  message.value = null
  try {
    const { data, errors } = await createEvenement(payload)
    if (errors && Object.keys(errors).length > 0){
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
    console.error('Error creating evenement:',error)
    openPopup()
  } finally {
    freezeStore.unfreeze()
  }
}


</script>
<style scoped></style>
