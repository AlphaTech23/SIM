<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <div v-if="inscriptionEvenement">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label for="inscriptionEvenementId" class="block text-sm font-medium mb-1">Id</label>
            <div id="inscriptionEvenementId" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ inscriptionEvenement.id ? $n(inscriptionEvenement.id, 'decimal') : '--' }}</span>
              
            </div>
          </div>
          <div>
            <label for="inscriptionEvenementIdevenementEvenements" class="block text-sm font-medium mb-1">Evenement</label>
            <div id="inscriptionEvenementIdevenementEvenements" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ inscriptionEvenement.idevenementEvenements?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="inscriptionEvenementIdutilisateurMembres" class="block text-sm font-medium mb-1">Membre</label>
            <div id="inscriptionEvenementIdutilisateurMembres" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ inscriptionEvenement.idutilisateurMembres?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="inscriptionEvenementDateInscription" class="block text-sm font-medium mb-1">Date inscription</label>
            <div id="inscriptionEvenementDateInscription" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ inscriptionEvenement.dateInscription ?? '' }}</span>
              
            </div>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton @click="goToUpdateFormView(inscriptionEvenement)" class="btn btn-outline btn-neutral">
            <EditIcon class="mr-2" />
            <span>{{ $t('button.update') }}</span>
          </GenesisButton>
          <GenesisButton 
            @click="openDeletePopup(inscriptionEvenement)" 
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
    :message="`Êtes-vous sûr de vouloir supprimer InscriptionEvenement inscriptionEvenement?.id ?`"
    subMessage="Cette action est irréversible."
    @confirm="confirmDelete"
    @cancel="closePopup"
  />
  
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

import type { InscriptionEvenement } from '@/models/InscriptionEvenementModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import { usePopup } from '@/composables/usePopup'
import { useInscriptionEvenements } from '@/composables/useInscriptionEvenements'
import DeleteConfirmationPopup from '@/components/popup/DeleteConfirmationPopup.vue'
import TrashIcon from '@/components/icons/TrashIcon.vue'
import EditIcon from '@/components/icons/EditIcon.vue'
import { useDateFormat } from '@/composables/useDateFormat'




const props = defineProps({
  inscriptionEvenement: {
    type: Object as PropType<InscriptionEvenement>,
    required: true,
  },
})
// Stores
const { closePopup, openPopup, visible: deletePopup } = usePopup(false)
const { deleteInscriptionEvenement, goToListView, goToUpdateFormView } = useInscriptionEvenements()

// Methods
const openDeletePopup = (entity: InscriptionEvenement) => {
  if (!entity) return
  openPopup()
}

const confirmDelete = async () => {
  const { success, error } = await deleteInscriptionEvenement(props.inscriptionEvenement)
  if (!success) console.error(error)
  closePopup()
  goToListView()
}

const { formatDate } = useDateFormat();



</script>
<style scoped></style>
