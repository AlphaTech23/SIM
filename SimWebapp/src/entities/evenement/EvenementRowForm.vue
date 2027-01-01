<script setup lang="ts">
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'
import GenesisInput from '@/components/form/GenesisInput.vue'





import { ref, onMounted} from 'vue'
import { Evenement, EvenementFormDTO } from '@/models/EvenementModel'
import TrashIcon from '@/components/icons/TrashIcon.vue'


const props = defineProps<{
  internalId: number
  evenement: Evenement
  violations?: Record<string, string> | null
  parentClassName?: string
  parentFieldName?: string
}>()

const emit = defineEmits<{
  (e: 'request:remove'): void
  (e: 'udpate:model-value', value: EvenementFormDTO): void
}>()

const formModel = ref<EvenementFormDTO>(EvenementFormDTO.parse(props.evenement))


// Masque la FK correspondant au parent courant (résolu à l'exécution via parentFieldName ou parentClassName)
const isParentFK = (fieldName: string, fkType: string) => {
  if (props.parentFieldName) {
    return fieldName.toLowerCase() === props.parentFieldName.toLowerCase()
  }
  return !!props.parentClassName && fkType.toLowerCase() === props.parentClassName.toLowerCase()
}

const idvisibiliteVisibilitesSearchField = Evenement.getSearchFieldByKey('idvisibiliteVisibilites')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idvisibiliteVisibilitesDefaultValue = props.evenement
  ? (props.evenement?.idvisibiliteVisibilites?.getKeyValue?.() ?? undefined)
  : undefined
const idorganisateurMembresSearchField = Evenement.getSearchFieldByKey('idorganisateurMembres')
// getKeyValue() = identifiant de la FK (attendu par le select), et non getReferenceValue() = libellé
const idorganisateurMembresDefaultValue = props.evenement
  ? (props.evenement?.idorganisateurMembres?.getKeyValue?.() ?? undefined)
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
    <td>
      <GenesisInput
        :violation="violations ? violations['titreEvenement'] : undefined"
        placeholder="Enter Titre evenement"
        type="text"  
        v-model="formModel.titreEvenement"
        :value="formModel.titreEvenement"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['lieuEvenement'] : undefined"
        placeholder="Enter Lieu evenement"
        type="text"  
        v-model="formModel.lieuEvenement"
        :value="formModel.lieuEvenement"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['dateEvenement'] : undefined"
        placeholder="Enter Date evenement"
        type="datetime-local"  
        v-model="formModel.dateEvenement"
        :value="formModel.dateEvenement"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['dateFin'] : undefined"
        placeholder="Enter Date fin"
        type="datetime-local"  
        v-model="formModel.dateFin"
        :value="formModel.dateFin"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['descriptions'] : undefined"
        placeholder="Enter Descriptions"
        type="text"  
        v-model="formModel.descriptions"
        :value="formModel.descriptions"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td>
      <GenesisInput
        :violation="violations ? violations['miniatureEvenement'] : undefined"
        placeholder="Enter Miniature evenement"
        type="text"  
        v-model="formModel.miniatureEvenement"
        :value="formModel.miniatureEvenement"
        @update:model-value="(newVal) => updateModel()"
      />
    </td>
    
    <td v-if="!isParentFK('idvisibiliteVisibilites', 'Visibilite')">
      <GenesisSelectSearchCriteria
        v-if="idvisibiliteVisibilitesSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idvisibiliteVisibilites'] : undefined"
        placeholder="Select Idvisibilite visibilites"
        key="EvenementIdvisibiliteVisibilites"
        :search-function="idvisibiliteVisibilitesSearchField?.multicriteriaSelect.searchFunction"
        :filters="idvisibiliteVisibilitesSearchField?.multicriteriaSelect.filters"
        :default-value="idvisibiliteVisibilitesDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idvisibiliteVisibilites = String(selectedValue)
            updateModel()
          }
        "
      />
    </td>
    
    <td v-if="!isParentFK('idorganisateurMembres', 'Membre')">
      <GenesisSelectSearchCriteria
        v-if="idorganisateurMembresSearchField?.multicriteriaSelect"
        :violation="violations ? violations['idorganisateurMembres'] : undefined"
        placeholder="Select Idorganisateur membres"
        key="EvenementIdorganisateurMembres"
        :search-function="idorganisateurMembresSearchField?.multicriteriaSelect.searchFunction"
        :filters="idorganisateurMembresSearchField?.multicriteriaSelect.filters"
        :default-value="idorganisateurMembresDefaultValue"
        @option-selected="
          (selectedValue) => {
            formModel.idorganisateurMembres = String(selectedValue)
            updateModel()
          }
        "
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
