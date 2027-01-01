<script setup lang="ts">
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'
import GenesisInput from '@/components/form/GenesisInput.vue'





import { ref, onMounted} from 'vue'
import { EvenementsStatut, EvenementsStatutFormDTO } from '@/models/EvenementsStatutModel'
import TrashIcon from '@/components/icons/TrashIcon.vue'


const props = defineProps<{
  internalId: number
  evenementsStatut: EvenementsStatut
  violations?: Record<string, string> | null
  parentClassName?: string
  parentFieldName?: string
}>()

const emit = defineEmits<{
  (e: 'request:remove'): void
  (e: 'udpate:model-value', value: EvenementsStatutFormDTO): void
}>()

const formModel = ref<EvenementsStatutFormDTO>(EvenementsStatutFormDTO.parse(props.evenementsStatut))


// Masque la FK correspondant au parent courant (résolu à l'exécution via parentFieldName ou parentClassName)
const isParentFK = (fieldName: string, fkType: string) => {
  if (props.parentFieldName) {
    return fieldName.toLowerCase() === props.parentFieldName.toLowerCase()
  }
  return !!props.parentClassName && fkType.toLowerCase() === props.parentClassName.toLowerCase()
}

const idevenementEvenementsSearchField = EvenementsStatut.getSearchFieldByKey('idevenementEvenements')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idevenementEvenementsDefaultValue = props.evenementsStatut
  ? (props.evenementsStatut?.idevenementEvenements?.getKeyValue?.() ?? undefined)
  : undefined
const idstatutevenementStatutEvenementsSearchField = EvenementsStatut.getSearchFieldByKey('idstatutevenementStatutEvenements')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idstatutevenementStatutEvenementsDefaultValue = props.evenementsStatut
  ? (props.evenementsStatut?.idstatutevenementStatutEvenements?.getKeyValue?.() ?? undefined)
  : undefined
const idmodifieurMembresSearchField = EvenementsStatut.getSearchFieldByKey('idmodifieurMembres')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idmodifieurMembresDefaultValue = props.evenementsStatut
  ? (props.evenementsStatut?.idmodifieurMembres?.getKeyValue?.() ?? undefined)
  : undefined


function removeRow() {
  emit('request:remove')
}

function updateModel() {
  emit('udpate:model-value', formModel.value)
}




onMounted(() => {
  updateModel()
})
</script>

<template>
  <tr>
    <td>
      {{ internalId }}
    </td>
    <td v-if="!isParentFK('idevenementEvenements', 'Evenement')">
      <GenesisSelectSearchCriteria
        v-if="idevenementEvenementsSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idevenementEvenements'] : undefined"
        placeholder="Select Idevenement evenements"
        key="EvenementsStatutIdevenementEvenements"
        :search-function="idevenementEvenementsSearchField?.multicriteriaSelect.searchFunction"
        :filters="idevenementEvenementsSearchField?.multicriteriaSelect.filters"
        :default-value="idevenementEvenementsDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idevenementEvenements = String(selectedValue)
            updateModel()
          }
        "
      />
    </td>
    
    <td v-if="!isParentFK('idstatutevenementStatutEvenements', 'StatutEvenement')">
      <GenesisSelectSearchCriteria
        v-if="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idstatutevenementStatutEvenements'] : undefined"
        placeholder="Select Idstatutevenement statut evenements"
        key="EvenementsStatutIdstatutevenementStatutEvenements"
        :search-function="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect.searchFunction"
        :filters="idstatutevenementStatutEvenementsSearchField?.multicriteriaSelect.filters"
        :default-value="idstatutevenementStatutEvenementsDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idstatutevenementStatutEvenements = String(selectedValue)
            updateModel()
          }
        "
      />
    </td>
    
    <td v-if="!isParentFK('idmodifieurMembres', 'Membre')">
      <GenesisSelectSearchCriteria
        v-if="idmodifieurMembresSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idmodifieurMembres'] : undefined"
        placeholder="Select Idmodifieur membres"
        key="EvenementsStatutIdmodifieurMembres"
        :search-function="idmodifieurMembresSearchField?.multicriteriaSelect.searchFunction"
        :filters="idmodifieurMembresSearchField?.multicriteriaSelect.filters"
        :default-value="idmodifieurMembresDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idmodifieurMembres = String(selectedValue)
            updateModel()
          }
        "
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['dateModification'] : undefined"
        placeholder="Enter Date modification"
        type="datetime-local"  
        v-model="formModel.dateModification"
        :value="formModel.dateModification"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    
    <td class="text-center">
      <button type="button" title="delete row" @click="removeRow" class="btn btn-error btn-outline">
        <TrashIcon />
      </button>
    </td>
  </tr>
  
  
</template>

<style scoped></style>
