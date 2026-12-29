<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <form @submit.prevent="handleSubmit" class="grid grid-cols-1 w-7/12 gap-4 mx-auto">
      <!-- <form @submit.prevent="handleSubmit" class=""> -->
        <div class="grid grid-cols-1 gap-4">
          <!-- Libelle -->
          <GenesisInput
            label="Libelle"
            :violation="violations ? violations['libelle'] : undefined"
            placeholder="Enter Libelle"
            type="text"  
            v-model="formModel.libelle"
            :value="formModel.libelle"
          />
          
        </div>
        
        <!-- Action buttons -->
        <div class="flex justify-end gap-3 mt-6">
          <GenesisButton type="submit" class="btn btn-primary text-primary-content" :label="submitLabel" />
          <GenesisButton @click="cancelForm" class="btn btn-outline btn-error" :label="$t('button.cancel')" />
        </div>
      </form>
    </div>
  </div>
  
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { StatutEvenement, StatutEvenementFormDTO } from '@/models/StatutEvenementModel.ts'
import GenesisButton from '@/components/button/GenesisButton.vue'





import GenesisInput from '@/components/form/GenesisInput.vue'


const props = defineProps<{
  statutEvenement?: StatutEvenement
  violations?: Record<string, string> | null
  submitLabel?: string
}>()

const emit = defineEmits<{
  (e: 'submit', payload: Partial<StatutEvenementFormDTO>): void
  (e: 'cancel', payload: Partial<StatutEvenementFormDTO>): void
}>()


const formModel = ref<Partial<StatutEvenementFormDTO>>({ ...StatutEvenementFormDTO.parse(props.statutEvenement) })



async function handleSubmit() {
  const data: any = { ...formModel.value }
  const fileFieldNames = [
    
  ]
  Object.keys(data).forEach(key => {
    if (data[key] === ''
            || data[key] === undefined
            || (data[key] === null && !fileFieldNames.includes(key))) {
        delete data[key];
    }
  });
  
  
  emit('submit', data)
}

function cancelForm() {
  emit('cancel', formModel.value)
}

</script>
<style scoped></style>
