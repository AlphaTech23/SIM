<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <form @submit.prevent="handleSubmit" class="grid grid-cols-1 w-7/12 gap-4 mx-auto">
      <!-- <form @submit.prevent="handleSubmit" class=""> -->
        <div class="grid grid-cols-1 gap-4">
          <!-- Idevenement evenements FK -->
          <GenesisSelectSearchCriteria
            v-if="idevenementEvenementsSearchField?.multicriteriaSelect"
            label="Idevenement evenements"
            key="inscriptionEvenementIdevenementEvenements"
            :search-function="idevenementEvenementsSearchField?.multicriteriaSelect.searchFunction"
            :filters="idevenementEvenementsSearchField?.multicriteriaSelect.filters"
            :default-value="idevenementEvenementsDefaultValue"
            :violation="violations ? violations['idevenementEvenements'] : undefined"
            @option-selected="(selectedValue) => (formModel.idevenementEvenements = String(selectedValue))"
          />
          
          <!-- Idutilisateur membres FK -->
          <GenesisSelectSearchCriteria
            v-if="idutilisateurMembresSearchField?.multicriteriaSelect"
            label="Idutilisateur membres"
            key="inscriptionEvenementIdutilisateurMembres"
            :search-function="idutilisateurMembresSearchField?.multicriteriaSelect.searchFunction"
            :filters="idutilisateurMembresSearchField?.multicriteriaSelect.filters"
            :default-value="idutilisateurMembresDefaultValue"
            :violation="violations ? violations['idutilisateurMembres'] : undefined"
            @option-selected="(selectedValue) => (formModel.idutilisateurMembres = String(selectedValue))"
          />
          
          <!-- Date inscription -->
          <GenesisInput
            label="Date inscription"
            :violation="violations ? violations['dateInscription'] : undefined"
            placeholder="Enter Date inscription"
            type="datetime-local"  
            v-model="formModel.dateInscription"
            :value="formModel.dateInscription"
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
import { InscriptionEvenement, InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel.ts'
import GenesisButton from '@/components/button/GenesisButton.vue'





import GenesisInput from '@/components/form/GenesisInput.vue'
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'


const props = defineProps<{
  inscriptionEvenement?: InscriptionEvenement
  violations?: Record<string, string> | null
  submitLabel?: string
}>()

const emit = defineEmits<{
  (e: 'submit', payload: Partial<InscriptionEvenementFormDTO>): void
  (e: 'cancel', payload: Partial<InscriptionEvenementFormDTO>): void
}>()


const formModel = ref<Partial<InscriptionEvenementFormDTO>>({ ...InscriptionEvenementFormDTO.parse(props.inscriptionEvenement) })

const idevenementEvenementsSearchField = InscriptionEvenement.getSearchFieldByKey('idevenementEvenements')
const idevenementEvenementsDefaultValue = props.inscriptionEvenement
? (props.inscriptionEvenement?.idevenementEvenements?.getKeyValue?.() ?? undefined)
: undefined
const idutilisateurMembresSearchField = InscriptionEvenement.getSearchFieldByKey('idutilisateurMembres')
const idutilisateurMembresDefaultValue = props.inscriptionEvenement
? (props.inscriptionEvenement?.idutilisateurMembres?.getKeyValue?.() ?? undefined)
: undefined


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
