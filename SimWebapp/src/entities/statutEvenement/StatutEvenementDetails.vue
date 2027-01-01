<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <div v-if="statutEvenement">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label for="statutEvenementId" class="block text-sm font-medium mb-1">Id</label>
            <div id="statutEvenementId" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ statutEvenement.id ? $n(statutEvenement.id, 'decimal') : '--' }}</span>
              
            </div>
          </div>
          <div>
            <label for="statutEvenementLibelle" class="block text-sm font-medium mb-1">Libelle</label>
            <div id="statutEvenementLibelle" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ statutEvenement.libelle ?? '' }}</span>
              
            </div>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton @click="goToUpdateFormView(statutEvenement)" class="btn btn-outline btn-neutral">
            <EditIcon class="mr-2" />
            <span>{{ $t('button.update') }}</span>
          </GenesisButton>
          <GenesisButton 
            @click="openDeletePopup(statutEvenement)" 
            class="btn-outline btn-error hover:text-white"
          >
            <TrashIcon class="mr-2" />
            <span>{{ $t('button.delete') }}</span>
          </GenesisButton>
        </div>
      </div>
    </div>
  </div>
  <DeleteConfirmationPopup
    :visible="deletePopup"
    :message="`Êtes-vous sûr de vouloir supprimer StatutEvenement statutEvenement?.id ?`"
    subMessage="Cette action est irréversible."
    @confirm="confirmDelete"
    @cancel="closePopup"
  />
  
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

import type { StatutEvenement } from '@/models/StatutEvenementModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import { usePopup } from '@/composables/usePopup'
import { useStatutEvenements } from '@/composables/useStatutEvenements'
import DeleteConfirmationPopup from '@/components/popup/DeleteConfirmationPopup.vue'
import TrashIcon from '@/components/icons/TrashIcon.vue'
import EditIcon from '@/components/icons/EditIcon.vue'
import { useDateFormat } from '@/composables/useDateFormat'




const props = defineProps({
  statutEvenement: {
    type: Object as PropType<StatutEvenement>,
    required: true,
  },
})
// Stores
const { closePopup, openPopup, visible: deletePopup } = usePopup(false)
const { deleteStatutEvenement, goToListView, goToUpdateFormView } = useStatutEvenements()

// Methods
const openDeletePopup = (entity: StatutEvenement) => {
  if (!entity) return
  openPopup()
}

const confirmDelete = async () => {
  const { success, error } = await deleteStatutEvenement(props.statutEvenement)
  if (!success) console.error(error)
  closePopup()
  goToListView()
}

const { formatDate } = useDateFormat();



</script>
<style scoped></style>
