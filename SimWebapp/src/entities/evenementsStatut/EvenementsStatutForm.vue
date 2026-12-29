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
            key="evenementsStatutIdevenementEvenements"
            :search-function="idevenementEvenementsSearchField?.multicriteriaSelect.searchFunction"
            :filters="idevenementEvenementsSearchField?.multicriteriaSelect.filters"
            :default-value="idevenementEvenementsDefaultValue"
            :violation="violations ? violations['idevenementEvenements'] : undefined"
            @option-selected="(selectedValue) => (formModel.idevenementEvenements = String(selectedValue))"
          />
          
          <!-- Idstatutevenement statut evenements FK -->
          <GenesisSelectSearchCriteria
            v-if="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect"
            label="Idstatutevenement statut evenements"
            key="evenementsStatutIdstatutevenementStatutEvenements"
            :search-function="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect.searchFunction"
            :filters="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect.filters"
            :default-value="idstatutevenementStatutEvenementsDefaultValue"
            :violation="violations ? violations['idstatutevenementStatutEvenements'] : undefined"
            @option-selected="(selectedValue) => (formModel.idstatutevenementStatutEvenements = String(selectedValue))"
          />
          
          <!-- Idmodifieur membres FK -->
          <GenesisSelectSearchCriteria
            v-if="idmodifieurMembresSearchField?.multicriteriaSelect"
            label="Idmodifieur membres"
            key="evenementsStatutIdmodifieurMembres"
            :search-function="idmodifieurMembresSearchField?.multicriteriaSelect.searchFunction"
            :filters="idmodifieurMembresSearchField?.multicriteriaSelect.filters"
            :default-value="idmodifieurMembresDefaultValue"
            :violation="violations ? violations['idmodifieurMembres'] : undefined"
            @option-selected="(selectedValue) => (formModel.idmodifieurMembres = String(selectedValue))"
          />
          
          <!-- Date modification -->
          <GenesisInput
            label="Date modification"
            :violation="violations ? violations['dateModification'] : undefined"
            placeholder="Enter Date modification"
            type="datetime-local"  
            v-model="formModel.dateModification"
            :value="formModel.dateModification"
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
import { EvenementsStatut, EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel.ts'
import GenesisButton from '@/components/button/GenesisButton.vue'





import GenesisInput from '@/components/form/GenesisInput.vue'
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'


const props = defineProps<{
  evenementsStatut?: EvenementsStatut
  violations?: Record<string, string> | null
  submitLabel?: string
}>()

const emit = defineEmits<{
  (e: 'submit', payload: Partial<EvenementsStatutFormDTO>): void
  (e: 'cancel', payload: Partial<EvenementsStatutFormDTO>): void
}>()


const formModel = ref<Partial<EvenementsStatutFormDTO>>({ ...EvenementsStatutFormDTO.parse(props.evenementsStatut) })

const idevenementEvenementsSearchField = EvenementsStatut.getSearchFieldByKey('idevenementEvenements')
const idevenementEvenementsDefaultValue = props.evenementsStatut
? (props.evenementsStatut?.idevenementEvenements?.getKeyValue?.() ?? undefined)
: undefined
const idstatutevenementStatutEvenementsSearchField = EvenementsStatut.getSearchFieldByKey('idstatutevenementStatutEvenements')
const idstatutevenementStatutEvenementsDefaultValue = props.evenementsStatut
? (props.evenementsStatut?.idstatutevenementStatutEvenements?.getKeyValue?.() ?? undefined)
: undefined
const idmodifieurMembresSearchField = EvenementsStatut.getSearchFieldByKey('idmodifieurMembres')
const idmodifieurMembresDefaultValue = props.evenementsStatut
? (props.evenementsStatut?.idmodifieurMembres?.getKeyValue?.() ?? undefined)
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
