<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <div v-if="evenement">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label for="evenementId" class="block text-sm font-medium mb-1">Id</label>
            <div id="evenementId" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.id ? $n(evenement.id, 'decimal') : '--' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementTitreEvenement" class="block text-sm font-medium mb-1">Titre evenement</label>
            <div id="evenementTitreEvenement" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.titreEvenement ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementLieuEvenement" class="block text-sm font-medium mb-1">Lieu evenement</label>
            <div id="evenementLieuEvenement" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.lieuEvenement ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementDateEvenement" class="block text-sm font-medium mb-1">Date evenement</label>
            <div id="evenementDateEvenement" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.dateEvenement ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementDateFin" class="block text-sm font-medium mb-1">Date fin</label>
            <div id="evenementDateFin" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.dateFin ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementDescriptions" class="block text-sm font-medium mb-1">Descriptions</label>
            <div id="evenementDescriptions" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.descriptions ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementMiniatureEvenement" class="block text-sm font-medium mb-1">Miniature evenement</label>
            <div id="evenementMiniatureEvenement" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.miniatureEvenement ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementIdvisibiliteVisibilites" class="block text-sm font-medium mb-1">Visibilite</label>
            <div id="evenementIdvisibiliteVisibilites" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.idvisibiliteVisibilites?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
          <div>
            <label for="evenementIdorganisateurMembres" class="block text-sm font-medium mb-1">Membre</label>
            <div id="evenementIdorganisateurMembres" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ evenement.idorganisateurMembres?.getKeyValue() ?? '' }}</span>
              
            </div>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton @click="goToUpdateFormView(evenement)" class="btn btn-outline btn-neutral">
            <EditIcon class="mr-2" />
            <span>{{ $t('button.update') }}</span>
          </GenesisButton>
          <GenesisButton 
            @click="openDeletePopup(evenement)" 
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
    :message="`Êtes-vous sûr de vouloir supprimer Evenement evenement?.id ?`"
    subMessage="Cette action est irréversible."
    @confirm="confirmDelete"
    @cancel="closePopup"
  />
  
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

import type { Evenement } from '@/models/EvenementModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import { usePopup } from '@/composables/usePopup'
import { useEvenements } from '@/composables/useEvenements'
import DeleteConfirmationPopup from '@/components/popup/DeleteConfirmationPopup.vue'
import TrashIcon from '@/components/icons/TrashIcon.vue'
import EditIcon from '@/components/icons/EditIcon.vue'
import { useDateFormat } from '@/composables/useDateFormat'




const props = defineProps({
  evenement: {
    type: Object as PropType<Evenement>,
    required: true,
  },
})
// Stores
const { closePopup, openPopup, visible: deletePopup } = usePopup(false)
const { deleteEvenement, goToListView, goToUpdateFormView } = useEvenements()

// Methods
const openDeletePopup = (entity: Evenement) => {
  if (!entity) return
  openPopup()
}

const confirmDelete = async () => {
  const { success, error } = await deleteEvenement(props.evenement)
  if (!success) console.error(error)
  closePopup()
  goToListView()
}

const { formatDate } = useDateFormat();



</script>
<style scoped></style>
