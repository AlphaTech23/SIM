<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <div v-if="evenementsStatut">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label for="evenementsStatutId" class="block text-sm font-medium mb-1">Id</label>
            <div id="evenementsStatutId" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenementsStatut.id ? $n(evenementsStatut.id, 'decimal') : '--' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementsStatutIdevenementEvenements" class="block text-sm font-medium mb-1">Evenement</label>
            <div id="evenementsStatutIdevenementEvenements" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenementsStatut.idevenementEvenements?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementsStatutIdstatutevenementStatutEvenements" class="block text-sm font-medium mb-1">Statut evenement</label>
            <div id="evenementsStatutIdstatutevenementStatutEvenements" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenementsStatut.idstatutevenementStatutEvenements?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementsStatutIdmodifieurMembres" class="block text-sm font-medium mb-1">Membre</label>
            <div id="evenementsStatutIdmodifieurMembres" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenementsStatut.idmodifieurMembres?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementsStatutDateModification" class="block text-sm font-medium mb-1">Date modification</label>
            <div id="evenementsStatutDateModification" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenementsStatut.dateModification ?? '' }}</span>
              
            </div>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton @click="goToUpdateFormView(evenementsStatut)" class="btn btn-outline btn-neutral">
            <EditIcon class="mr-2" />
            <span>{{ $t('button.update') }}</span>
          </GenesisButton>
          <GenesisButton 
            @click="openDeletePopup(evenementsStatut)" 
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
    :message="`Êtes-vous sûr de vouloir supprimer EvenementsStatut evenementsStatut?.id ?`"
    subMessage="Cette action est irréversible."
    @confirm="confirmDelete"
    @cancel="closePopup"
  />
  
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

import type { EvenementsStatut } from '@/models/EvenementsStatutModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import { usePopup } from '@/composables/usePopup'
import { useEvenementsStatuts } from '@/composables/useEvenementsStatuts'
import DeleteConfirmationPopup from '@/components/popup/DeleteConfirmationPopup.vue'
import TrashIcon from '@/components/icons/TrashIcon.vue'
import EditIcon from '@/components/icons/EditIcon.vue'
import { useDateFormat } from '@/composables/useDateFormat'




const props = defineProps({
  evenementsStatut: {
    type: Object as PropType<EvenementsStatut>,
    required: true,
  },
})
// Stores
const { closePopup, openPopup, visible: deletePopup } = usePopup(false)
const { deleteEvenementsStatut, goToListView, goToUpdateFormView } = useEvenementsStatuts()

// Methods
const openDeletePopup = (entity: EvenementsStatut) => {
  if (!entity) return
  openPopup()
}

const confirmDelete = async () => {
  const { success, error } = await deleteEvenementsStatut(props.evenementsStatut)
  if (!success) console.error(error)
  closePopup()
  goToListView()
}

const { formatDate } = useDateFormat();



</script>
<style scoped></style>
