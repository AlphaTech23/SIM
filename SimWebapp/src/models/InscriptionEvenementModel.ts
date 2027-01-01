import { BaseModel } from './BaseModel'
import { type EntitySearchField } from './EntityModel'
import { createSelectSearchFunction, createMulticriteriatSearchFunction } from './SelectOption'
import { Evenement } from './EvenementModel'
import * as evenementService from '@/services/EvenementService'
import { Membre } from './MembreModel'
import * as membreService from '@/services/MembreService'

export interface IInscriptionEvenement {
  id?: number
  idevenementEvenements?: Evenement
  idutilisateurMembres?: Membre
  dateInscription?: Date
}

export class InscriptionEvenement extends BaseModel implements IInscriptionEvenement {
  id?: number
  idevenementEvenements?: Evenement
  idutilisateurMembres?: Membre
  dateInscription?: Date

  constructor(data?: Partial<IInscriptionEvenement>) {
    super()
    this.id = data?.id
    this.idevenementEvenements = data?.idevenementEvenements
      ? new Evenement(data?.idevenementEvenements)
      : undefined
    this.idutilisateurMembres = data?.idutilisateurMembres
      ? new Membre(data?.idutilisateurMembres)
      : undefined
    this.dateInscription = data?.dateInscription
  }

  static override getKey(): string {
    return 'id'
  }

  public override getKeyValue(): string {
    return String(this.id)
  }

  static override getReferenceKey(): string {
    return 'dateInscription'
  }

  public override getReferenceValue(): string {
    return String(this.dateInscription)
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
      key: 'idutilisateurMembres',
      label: 'Idutilisateur',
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
      key: 'dateInscription',
      label: 'Date inscription',
      type: 'datetime-local',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
  ]
}


export class InscriptionEvenementFormDTO {
  id?: number
  idevenementEvenements?: string
  
  idutilisateurMembres?: string
  
  dateInscription?: Date

  constructor(data?: Partial<InscriptionEvenementFormDTO>) {
    this.id = data?.id
    this.idevenementEvenements = data?.idevenementEvenements ?? ""
    
    this.idutilisateurMembres = data?.idutilisateurMembres ?? ""
    
    this.dateInscription = data?.dateInscription
  }

  static parse(data?: Partial<IInscriptionEvenement> | IInscriptionEvenement | null) {
    const instance = new InscriptionEvenementFormDTO()
    instance.id = data?.id
    instance.idevenementEvenements = data?.idevenementEvenements?.getKeyValue()?.toString()
    
    instance.idutilisateurMembres = data?.idutilisateurMembres?.getKeyValue()?.toString()
    
    instance.dateInscription = data?.dateInscription
    return instance
  }

  static parseList(data?: InscriptionEvenement[] | null): InscriptionEvenementFormDTO[] {
    if (!data || data.length === 0) return []
    return data.map((item) => InscriptionEvenementFormDTO.parse(item))
  }

  async toEntity(): Promise<Partial<InscriptionEvenement>> {
    const entity: Partial<InscriptionEvenement> = new InscriptionEvenement({
      id: this.id,
      
      dateInscription: this.dateInscription,
      
    })

    if (this.idevenementEvenements && this.idevenementEvenements.length > 0) {
      const related = await evenementService.getById(Number(this.idevenementEvenements));
      entity.idevenementEvenements = related.data as Evenement;
    }
    if (this.idutilisateurMembres && this.idutilisateurMembres.length > 0) {
      const related = await membreService.getById(Number(this.idutilisateurMembres));
      entity.idutilisateurMembres = related.data as Membre;
    }
    return entity
  }

  static async toEntities(data?: InscriptionEvenementFormDTO[] | null){
      const entities: Promise<Partial<InscriptionEvenement>>[] = []
      data?.forEach(async (item) => {
        entities.push(item.toEntity())
      })
      return Promise.all(entities)
    }
}

