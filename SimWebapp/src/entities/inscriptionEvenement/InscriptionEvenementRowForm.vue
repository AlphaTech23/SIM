<script setup lang="ts">
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'
import GenesisInput from '@/components/form/GenesisInput.vue'





import { ref, onMounted} from 'vue'
import { InscriptionEvenement, InscriptionEvenementFormDTO } from '@/models/InscriptionEvenementModel'
import TrashIcon from '@/components/icons/TrashIcon.vue'


const props = defineProps<{
  internalId: number
  inscriptionEvenement: InscriptionEvenement
  violations?: Record<string, string> | null
  parentClassName?: string
  parentFieldName?: string
}>()

const emit = defineEmits<{
  (e: 'request:remove'): void
  (e: 'udpate:model-value', value: InscriptionEvenementFormDTO): void
}>()

const formModel = ref<InscriptionEvenementFormDTO>(InscriptionEvenementFormDTO.parse(props.inscriptionEvenement))


// Masque la FK correspondant au parent courant (résolu à l'exécution via parentFieldName ou parentClassName)
const isParentFK = (fieldName: string, fkType: string) => {
  if (props.parentFieldName) {
    return fieldName.toLowerCase() === props.parentFieldName.toLowerCase()
  }
  return !!props.parentClassName && fkType.toLowerCase() === props.parentClassName.toLowerCase()
}

const idevenementEvenementsSearchField = InscriptionEvenement.getSearchFieldByKey('idevenementEvenements')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idevenementEvenementsDefaultValue = props.inscriptionEvenement
  ? (props.inscriptionEvenement?.idevenementEvenements?.getKeyValue?.() ?? undefined)
  : undefined
const idutilisateurMembresSearchField = InscriptionEvenement.getSearchFieldByKey('idutilisateurMembres')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idutilisateurMembresDefaultValue = props.inscriptionEvenement
  ? (props.inscriptionEvenement?.idutilisateurMembres?.getKeyValue?.() ?? undefined)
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
        key="InscriptionEvenementIdevenementEvenements"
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
    
    <td v-if="!isParentFK('idutilisateurMembres', 'Membre')">
      <GenesisSelectSearchCriteria
        v-if="idutilisateurMembresSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idutilisateurMembres'] : undefined"
        placeholder="Select Idutilisateur membres"
        key="InscriptionEvenementIdutilisateurMembres"
        :search-function="idutilisateurMembresSearchField?.multicriteriaSelect.searchFunction"
        :filters="idutilisateurMembresSearchField?.multicriteriaSelect.filters"
        :default-value="idutilisateurMembresDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idutilisateurMembres = String(selectedValue)
            updateModel()
          }
        "
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['dateInscription'] : undefined"
        placeholder="Enter Date inscription"
        type="datetime-local"  
        v-model="formModel.dateInscription"
        :value="formModel.dateInscription"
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
