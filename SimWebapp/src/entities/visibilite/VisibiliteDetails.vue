<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <div v-if="visibilite">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label for="visibiliteId" class="block text-sm font-medium mb-1">Id</label>
            <div id="visibiliteId" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ visibilite.id ? $n(visibilite.id, 'decimal') : '--' }}</span>
              
            </div>
          </div>
          <div>
            <label for="visibiliteLibelle" class="block text-sm font-medium mb-1">Libelle</label>
            <div id="visibiliteLibelle" class="input w-full bg-base-100 cursor-default">
              
              <span>{{ visibilite.libelle ?? '' }}</span>
              
            </div>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton @click="goToUpdateFormView(visibilite)" class="btn btn-outline btn-neutral">
            <EditIcon class="mr-2" />
            <span>{{ $t('button.update') }}</span>
          </GenesisButton>
          <GenesisButton 
            @click="openDeletePopup(visibilite)" 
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
    :message="`Êtes-vous sûr de vouloir supprimer Visibilite visibilite?.id ?`"
    subMessage="Cette action est irréversible."
    @confirm="confirmDelete"
    @cancel="closePopup"
  />
  
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

import type { Visibilite } from '@/models/VisibiliteModel'
import GenesisButton from '@/components/button/GenesisButton.vue'
import { usePopup } from '@/composables/usePopup'
import { useVisibilites } from '@/composables/useVisibilites'
import DeleteConfirmationPopup from '@/components/popup/DeleteConfirmationPopup.vue'
import TrashIcon from '@/components/icons/TrashIcon.vue'
import EditIcon from '@/components/icons/EditIcon.vue'
import { useDateFormat } from '@/composables/useDateFormat'




const props = defineProps({
  visibilite: {
    type: Object as PropType<Visibilite>,
    required: true,
  },
})
// Stores
const { closePopup, openPopup, visible: deletePopup } = usePopup(false)
const { deleteVisibilite, goToListView, goToUpdateFormView } = useVisibilites()

// Methods
const openDeletePopup = (entity: Visibilite) => {
  if (!entity) return
  openPopup()
}

const confirmDelete = async () => {
  const { success, error } = await deleteVisibilite(props.visibilite)
  if (!success) console.error(error)
  closePopup()
  goToListView()
}

const { formatDate } = useDateFormat();



</script>
<style scoped></style>
