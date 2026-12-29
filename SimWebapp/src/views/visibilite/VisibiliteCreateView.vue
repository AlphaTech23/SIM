<template>
  <div class="w-full">
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-xl font-semibold text-base-content">
        {{ $t('entity.nav', { entity: 'Visibilite' }) }}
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

    <visibilite-form
      :submit-label="$t('entity.create.submitLabel', { entity: 'Visibilite' })"
      :evenementsData="initialEvenements"
      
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
import VisibiliteForm from '@/entities/visibilite/VisibiliteForm.vue'
import AlertPopup from '@/components/popup/AlertPopup.vue'
import GenesisButton from '@/components/button/GenesisButton.vue'
import LeftArrowIcon from '@/components/icons/LeftArrowIcon.vue'
import { VisibiliteFormDTO } from '@/models/VisibiliteModel'
import { useVisibilites } from '@/composables/useVisibilites'
import { usePopup } from '@/composables/usePopup'
import { useFreezeScreenStore } from '@/stores/useFreezeScreenStore'
import { ref } from 'vue'
import type { Evenement, EvenementFormDTO } from '@/models/EvenementModel'


const { createVisibilite, goToListView, message, viewVisibilite } = useVisibilites()
const { openPopup, closePopup, visible: alertPopup } = usePopup()
const freezeStore = useFreezeScreenStore()
const violations = ref<
  | {
    visibilite: Record<string, string>
    evenements: Record<string, string>[]
    
    }
  | undefined
>(undefined)
const initialEvenements = ref<Evenement[]>([])


const createHandler = async (payload: {
  visibilite: Partial<VisibiliteFormDTO>
  evenements: EvenementFormDTO[]
  
}) => {
  freezeStore.freeze('Creating a new Visibilite ...')
  violations.value = undefined
  message.value = null
  try {
    const { data, errors } = await createVisibilite(payload)
    if (errors && Object.keys(errors).length > 0){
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
    console.error('Error creating visibilite:',error)
    openPopup()
  } finally {
    freezeStore.unfreeze()
  }
}


</script>
<style scoped></style>
