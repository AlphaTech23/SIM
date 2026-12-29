<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <form @submit.prevent="handleSubmit" class="grid grid-cols-1 w-7/12 gap-4 mx-auto">
      <!-- <form @submit.prevent="handleSubmit" class=""> -->
        <div class="grid grid-cols-1 gap-4">
          <!-- Libelle -->
          <GenesisInput
            label="Libelle"
            :violation="visibiliteViolations ? visibiliteViolations['libelle'] : undefined"
            placeholder="Enter Libelle"
            type="text"
            v-model="formModel.libelle"
            :value="formModel.libelle"
          />
          
        </div>
        <EvenementTableForm
          :initial-data="evenementsData"
          :get-table-data-callback="setEvenements"
          :violations="evenementViolations"
          parentClassName="Visibilite"
          parentFieldName="idvisibiliteVisibilites"
          class="w-full"
        />
        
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
 import { ref, computed, onMounted } from 'vue'
import { Visibilite, VisibiliteFormDTO } from '@/models/VisibiliteModel.ts'
import GenesisButton from '@/components/button/GenesisButton.vue'





import GenesisInput from '@/components/form/GenesisInput.vue'
import{ EvenementFormDTO, type Evenement } from '@/models/EvenementModel.ts'
import EvenementTableForm from '@/entities/evenement/EvenementTableForm.vue'



const props = defineProps<{
  visibilite?: Visibilite
  
  evenementsData?: Evenement[]
  
  violations?:{
    visibilite: Record<string, string>
    evenements: Record<string, string>[]
    
  }
  
  submitLabel?: string
}>()

const emit = defineEmits<{
  (e: 'submit', payload: { visibilite: Partial<VisibiliteFormDTO>; evenements: EvenementFormDTO[] }): void
  (e: 'cancel', payload: Partial<VisibiliteFormDTO>): void
}>()

const visibiliteViolations = computed(() => props.violations ? props.violations.visibilite : {})
const evenementViolations = computed(() => props.violations ? props.violations.evenements : [])



const formModel = ref<Partial<VisibiliteFormDTO>>({ ...VisibiliteFormDTO.parse(props.visibilite) })



const evenements =ref<EvenementFormDTO[]>([])
const setEvenements = (data: EvenementFormDTO[]) => {
  evenements.value = data
}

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
  
  const evenementsFiltrees = evenements.value.filter(
    (evenement) => Object.keys(evenement).length > 0,
  )
  
  emit('submit', { visibilite: data, evenements: evenementsFiltrees })
  
}

function cancelForm() {
  emit('cancel', formModel.value)
}
onMounted(async () => {
  if (Array.isArray(props.evenementsData) && props.evenementsData.length > 0) {
    setEvenements(EvenementFormDTO.parseList(props.evenementsData))
  }
})

</script>
<style scoped></style>
