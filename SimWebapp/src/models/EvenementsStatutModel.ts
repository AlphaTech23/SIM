import { BaseModel } from './BaseModel'
import { type EntitySearchField } from './EntityModel'
import { createSelectSearchFunction, createMulticriteriatSearchFunction } from './SelectOption'
import { Evenement } from './EvenementModel'
import * as evenementService from '@/services/EvenementService'
import { StatutEvenement } from './StatutEvenementModel'
import * as statutEvenementService from '@/services/StatutEvenementService'
import { Membre } from './MembreModel'
import * as membreService from '@/services/MembreService'

export interface IEvenementsStatut {
  id?: number
  idevenementEvenements?: Evenement
  idstatutevenementStatutEvenements?: StatutEvenement
  idmodifieurMembres?: Membre
  dateModification?: Date
}

export class EvenementsStatut extends BaseModel implements IEvenementsStatut {
  id?: number
  idevenementEvenements?: Evenement
  idstatutevenementStatutEvenements?: StatutEvenement
  idmodifieurMembres?: Membre
  dateModification?: Date

  constructor(data?: Partial<IEvenementsStatut>) {
    super()
    this.id = data?.id
    this.idevenementEvenements = data?.idevenementEvenements
      ? new Evenement(data?.idevenementEvenements)
      : undefined
    this.idstatutevenementStatutEvenements = data?.idstatutevenementStatutEvenements
      ? new StatutEvenement(data?.idstatutevenementStatutEvenements)
      : undefined
    this.idmodifieurMembres = data?.idmodifieurMembres
      ? new Membre(data?.idmodifieurMembres)
      : undefined
    this.dateModification = data?.dateModification
  }

  static override getKey(): string {
    return 'id'
  }

  public override getKeyValue(): string {
    return String(this.id)
  }

  static override getReferenceKey(): string {
    return 'dateModification'
  }

  public override getReferenceValue(): string {
    return String(this.dateModification)
  }

  protected static override searchDaoMetadata: EntitySearchField[] = [
    {
      key: 'id',
      label: 'Id',
      type: 'string',
      sortable: true,
      showInTable: true,
      showInFilter: true,
      identifier: true 
    },
    
    {
      key: 'idevenementEvenements',
      label: 'Idevenement',
      type: 'select',
      searchKey: Evenement.getKey(),
      sortable: false,
      selectSearch: createSelectSearchFunction(Evenement, evenementService),
      multicriteriaSelect: {
        filters: Evenement.getAllSearchFieldsMetadata(),
        searchFunction: createMulticriteriatSearchFunction(evenementService),
      },
      showInTable: true,
      showInFilter: true,
    },
    
    {
      key: 'idstatutevenementStatutEvenements',
      label: 'Idstatutevenement',
      type: 'select',
      searchKey: StatutEvenement.getKey(),
      sortable: false,
      selectSearch: createSelectSearchFunction(StatutEvenement, statutEvenementService),
      multicriteriaSelect: {
        filters: StatutEvenement.getAllSearchFieldsMetadata(),
        searchFunction: createMulticriteriatSearchFunction(statutEvenementService),
      },
      showInTable: true,
      showInFilter: true,
    },
    
    {
      key: 'idmodifieurMembres',
      label: 'Idmodifieur',
      type: 'select',
      searchKey: Membre.getKey(),
      sortable: false,
      selectSearch: createSelectSearchFunction(Membre, membreService),
      multicriteriaSelect: {
        filters: Membre.getAllSearchFieldsMetadata(),
        searchFunction: createMulticriteriatSearchFunction(membreService),
      },
      showInTable: true,
      showInFilter: true,
    },
    
    { 
      key: 'dateModification',
      label: 'Date modification',
      type: 'datetime-local',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
  ]
}


export class EvenementsStatutFormDTO {
  id?: number
  idevenementEvenements?: string
  
  idstatutevenementStatutEvenements?: string
  
  idmodifieurMembres?: string
  
  dateModification?: Date

  constructor(data?: Partial<EvenementsStatutFormDTO>) {
    this.id = data?.id
    this.idevenementEvenements = data?.idevenementEvenements ?? ""
    
    this.idstatutevenementStatutEvenements = data?.idstatutevenementStatutEvenements ?? ""
    
    this.idmodifieurMembres = data?.idmodifieurMembres ?? ""
    
    this.dateModification = data?.dateModification
  }

  static parse(data?: Partial<IEvenementsStatut> | IEvenementsStatut | null) {
    const instance = new EvenementsStatutFormDTO()
    instance.id = data?.id
    instance.idevenementEvenements = data?.idevenementEvenements?.getKeyValue()?.toString()
    
    instance.idstatutevenementStatutEvenements = data?.idstatutevenementStatutEvenements?.getKeyValue()?.toString()
    
    instance.idmodifieurMembres = data?.idmodifieurMembres?.getKeyValue()?.toString()
    
    instance.dateModification = data?.dateModification
    return instance
  }

  static parseList(data?: EvenementsStatut[] | null): EvenementsStatutFormDTO[] {
    if (!data || data.length === 0) return []
    return data.map((item) => EvenementsStatutFormDTO.parse(item))
  }

  async toEntity(): Promise<Partial<EvenementsStatut>> {
    const entity: Partial<EvenementsStatut> = new EvenementsStatut({
      id: this.id,
      
      dateModification: this.dateModification,
      
    })

    if (this.idevenementEvenements && this.idevenementEvenements.length > 0) {
      const related = await evenementService.getById(Number(this.idevenementEvenements));
      entity.idevenementEvenements = related.data as Evenement;
    }
    if (this.idstatutevenementStatutEvenements && this.idstatutevenementStatutEvenements.length > 0) {
      const related = await statutEvenementService.getById(Number(this.idstatutevenementStatutEvenements));
      entity.idstatutevenementStatutEvenements = related.data as StatutEvenement;
    }
    if (this.idmodifieurMembres && this.idmodifieurMembres.length > 0) {
      const related = await membreService.getById(Number(this.idmodifieurMembres));
      entity.idmodifieurMembres = related.data as Membre;
    }
    return entity
  }

  static async toEntities(data?: EvenementsStatutFormDTO[] | null){
      const entities: Promise<Partial<EvenementsStatut>>[] = []
      data?.forEach(async (item) => {
        entities.push(item.toEntity())
      })
      return Promise.all(entities)
    }
}

