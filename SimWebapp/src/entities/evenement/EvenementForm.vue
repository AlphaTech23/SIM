<template>
  <div class="card bg-base-100">
    <div class="card-body">
      <form @submit.prevent="handleSubmit" class="grid grid-cols-1 w-7/12 gap-4 mx-auto">
      <!-- <form @submit.prevent="handleSubmit" class=""> -->
        <div class="grid grid-cols-1 gap-4">
          <!-- Titre evenement -->
          <GenesisInput
            label="Titre evenement"
            :violation="evenementViolations ? evenementViolations['titreEvenement'] : undefined"
            placeholder="Enter Titre evenement"
            type="text"
            v-model="formModel.titreEvenement"
            :value="formModel.titreEvenement"
          />
          
          <!-- Lieu evenement -->
          <GenesisInput
            label="Lieu evenement"
            :violation="evenementViolations ? evenementViolations['lieuEvenement'] : undefined"
            placeholder="Enter Lieu evenement"
            type="text"
            v-model="formModel.lieuEvenement"
            :value="formModel.lieuEvenement"
          />
          
          <!-- Date evenement -->
          <GenesisInput
            label="Date evenement"
            :violation="evenementViolations ? evenementViolations['dateEvenement'] : undefined"
            placeholder="Enter Date evenement"
            type="datetime-local"
            v-model="formModel.dateEvenement"
            :value="formModel.dateEvenement"
          />
          
          <!-- Date fin -->
          <GenesisInput
            label="Date fin"
            :violation="evenementViolations ? evenementViolations['dateFin'] : undefined"
            placeholder="Enter Date fin"
            type="datetime-local"
            v-model="formModel.dateFin"
            :value="formModel.dateFin"
          />
          
          <!-- Descriptions -->
          <GenesisInput
            label="Descriptions"
            :violation="evenementViolations ? evenementViolations['descriptions'] : undefined"
            placeholder="Enter Descriptions"
            type="text"
            v-model="formModel.descriptions"
            :value="formModel.descriptions"
          />
          
          <!-- Miniature evenement -->
          <GenesisInput
            label="Miniature evenement"
            :violation="evenementViolations ? evenementViolations['miniatureEvenement'] : undefined"
            placeholder="Enter Miniature evenement"
            type="text"
            v-model="formModel.miniatureEvenement"
            :value="formModel.miniatureEvenement"
          />
          
          <!-- Idvisibilite visibilites FK -->
          <GenesisSelectSearchCriteria
            v-if="idvisibiliteVisibilitesSearchField?.multicriteriaSelect"
            label="Idvisibilite visibilites"
            key="evenementIdvisibiliteVisibilites"
            :search-function="idvisibiliteVisibilitesSearchField?.multicriteriaSelect.searchFunction"
            :filters="idvisibiliteVisibilitesSearchField?.multicriteriaSelect.filters"
            :default-value="idvisibiliteVisibilitesDefaultValue"
            :violation="evenementViolations ? evenementViolations['idvisibiliteVisibilites'] : undefined"
            @option-selected="(selectedValue) => (formModel.idvisibiliteVisibilites = String(selectedValue))"
          />
          
          <!-- Idorganisateur membres FK -->
          <GenesisSelectSearchCriteria
            v-if="idorganisateurMembresSearchField?.multicriteriaSelect"
            label="Idorganisateur membres"
            key="evenementIdorganisateurMembres"
            :search-function="idorganisateurMembresSearchField?.multicriteriaSelect.searchFunction"
            :filters="idorganisateurMembresSearchField?.multicriteriaSelect.filters"
            :default-value="idorganisateurMembresDefaultValue"
            :violation="evenementViolations ? evenementViolations['idorganisateurMembres'] : undefined"
            @option-selected="(selectedValue) => (formModel.idorganisateurMembres = String(selectedValue))"
          />
          
        </div>
        <EvenementsStatutTableForm
          :initial-data="evenementsStatutsData"
          :get-table-data-callback="setEvenementsStatuts"
          :violations="evenementsStatutViolations"
          parentClassName="Evenement"
          parentFieldName="idevenementEvenements"
          class="w-full"
        />
        <InscriptionEvenementTableForm
          :initial-data="inscriptionEvenementsData"
          :get-table-data-callback="setInscriptionEvenements"
          :violations="inscriptionEvenementViolations"
          parentClassName="Evenement"
          parentFieldName="idevenementEvenements"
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
import { Evenement, EvenementFormDTO } from '@/models/EvenementModel.ts'
import GenesisButton from '@/components/button/GenesisButton.vue'





import GenesisInput from '@/components/form/GenesisInput.vue'
import GenesisSelectSearchCriteria from '@/components/form/GenesisSelectSearchCriteria.vue'
import{ EvenementsStatutFormDTO, type EvenementsStatut } from '@/models/EvenementsStatutModel.ts'
import EvenementsStatutTableForm from '@/entities/evenementsStatut/EvenementsStatutTableForm.vue'
import{ InscriptionEvenementFormDTO, type InscriptionEvenement } from '@/models/InscriptionEvenementModel.ts'
import InscriptionEvenementTableForm from '@/entities/inscriptionEvenement/InscriptionEvenementTableForm.vue'



const props = defineProps<{
  evenement?: Evenement
  
  evenementsStatutsData?: EvenementsStatut[]
  inscriptionEvenementsData?: InscriptionEvenement[]
  
  violations?:{
    evenement: Record<string, string>
    evenementsStatuts: Record<string, string>[]
    inscriptionEvenements: Record<string, string>[]
    
  }
  
  submitLabel?: string
}>()

const emit = defineEmits<{
  (e: 'submit', payload: { evenement: Partial<EvenementFormDTO>; evenementsStatuts: EvenementsStatutFormDTO[]; inscriptionEvenements: InscriptionEvenementFormDTO[] }): void
  (e: 'cancel', payload: Partial<EvenementFormDTO>): void
}>()

const evenementViolations = computed(() => props.violations ? props.violations.evenement : {})
const evenementsStatutViolations = computed(() => props.violations ? props.violations.evenementsStatuts : [])
const inscriptionEvenementViolations = computed(() => props.violations ? props.violations.inscriptionEvenements : [])



const formModel = ref<Partial<EvenementFormDTO>>({ ...EvenementFormDTO.parse(props.evenement) })

const idvisibiliteVisibilitesSearchField = Evenement.getSearchFieldByKey('idvisibiliteVisibilites')
const idvisibiliteVisibilitesDefaultValue = props.evenement
? (props.evenement?.idvisibiliteVisibilites?.getKeyValue?.() ?? undefined)
: undefined
const idorganisateurMembresSearchField = Evenement.getSearchFieldByKey('idorganisateurMembres')
const idorganisateurMembresDefaultValue = props.evenement
? (props.evenement?.idorganisateurMembres?.getKeyValue?.() ?? undefined)
: undefined


const evenementsStatuts =ref<EvenementsStatutFormDTO[]>([])
const setEvenementsStatuts = (data: EvenementsStatutFormDTO[]) => {
  evenementsStatuts.value = data
}
const inscriptionEvenements =ref<InscriptionEvenementFormDTO[]>([])
const setInscriptionEvenements = (data: InscriptionEvenementFormDTO[]) => {
  inscriptionEvenements.value = data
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
  
  const evenementsStatutsFiltrees = evenementsStatuts.value.filter(
    (evenementsStatut) => Object.keys(evenementsStatut).length > 0,
  )
  const inscriptionEvenementsFiltrees = inscriptionEvenements.value.filter(
    (inscriptionEvenement) => Object.keys(inscriptionEvenement).length > 0,
  )
  
  emit('submit', { evenement: data, evenementsStatuts: evenementsStatutsFiltrees, inscriptionEvenements: inscriptionEvenementsFiltrees })
  
}

function cancelForm() {
  emit('cancel', formModel.value)
}
onMounted(async () => {
  if (Array.isArray(props.evenementsStatutsData) && props.evenementsStatutsData.length > 0) {
    setEvenementsStatuts(EvenementsStatutFormDTO.parseList(props.evenementsStatutsData))
  }if (Array.isArray(props.inscriptionEvenementsData) && props.inscriptionEvenementsData.length > 0) {
    setInscriptionEvenements(InscriptionEvenementFormDTO.parseList(props.inscriptionEvenementsData))
  }
})

</script>
<style scoped></style>
