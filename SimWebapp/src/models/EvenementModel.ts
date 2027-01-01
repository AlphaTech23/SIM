import { BaseModel } from './BaseModel'
import { type EntitySearchField } from './EntityModel'
import { createSelectSearchFunction, createMulticriteriatSearchFunction } from './SelectOption'
import { Visibilite } from './VisibiliteModel'
import * as visibiliteService from '@/services/VisibiliteService'
import { Membre } from './MembreModel'
import * as membreService from '@/services/MembreService'

export interface IEvenement {
  id?: number
  titreEvenement?: string
  lieuEvenement?: string
  dateEvenement?: Date
  dateFin?: Date
  descriptions?: string
  miniatureEvenement?: string
  idvisibiliteVisibilites?: Visibilite
  idorganisateurMembres?: Membre
}

export class Evenement extends BaseModel implements IEvenement {
  id?: number
  titreEvenement?: string
  lieuEvenement?: string
  dateEvenement?: Date
  dateFin?: Date
  descriptions?: string
  miniatureEvenement?: string
  idvisibiliteVisibilites?: Visibilite
  idorganisateurMembres?: Membre

  constructor(data?: Partial<IEvenement>) {
    super()
    this.id = data?.id
    this.titreEvenement = data?.titreEvenement
    this.lieuEvenement = data?.lieuEvenement
    this.dateEvenement = data?.dateEvenement
    this.dateFin = data?.dateFin
    this.descriptions = data?.descriptions
    this.miniatureEvenement = data?.miniatureEvenement
    this.idvisibiliteVisibilites = data?.idvisibiliteVisibilites
      ? new Visibilite(data?.idvisibiliteVisibilites)
      : undefined
    this.idorganisateurMembres = data?.idorganisateurMembres
      ? new Membre(data?.idorganisateurMembres)
      : undefined
  }

  static override getKey(): string {
    return 'id'
  }

  public override getKeyValue(): string {
    return String(this.id)
  }

  static override getReferenceKey(): string {
    return 'titreEvenement'
  }

  public override getReferenceValue(): string {
    return String(this.titreEvenement)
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
      key: 'titreEvenement',
      label: 'Titre evenement',
      type: 'text',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    { 
      key: 'lieuEvenement',
      label: 'Lieu evenement',
      type: 'text',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    { 
      key: 'dateEvenement',
      label: 'Date evenement',
      type: 'datetime-local',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    { 
      key: 'dateFin',
      label: 'Date fin',
      type: 'datetime-local',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    { 
      key: 'descriptions',
      label: 'Descriptions',
      type: 'text',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    { 
      key: 'miniatureEvenement',
      label: 'Miniature evenement',
      type: 'text',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
    {
      key: 'idvisibiliteVisibilites',
      label: 'Idvisibilite',
      type: 'select',
      searchKey: Visibilite.getKey(),
      sortable: false,
      selectSearch: createSelectSearchFunction(Visibilite, visibiliteService),
      multicriteriaSelect: {
        filters: Visibilite.getAllSearchFieldsMetadata(),
        searchFunction: createMulticriteriatSearchFunction(visibiliteService),
      },
      showInTable: true,
      showInFilter: true,
    },
    
    {
      key: 'idorganisateurMembres',
      label: 'Idorganisateur',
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
    
  ]
}


export class EvenementFormDTO {
  id?: number
  titreEvenement?: string
  lieuEvenement?: string
  dateEvenement?: Date
  dateFin?: Date
  descriptions?: string
  miniatureEvenement?: string
  idvisibiliteVisibilites?: string
  
  idorganisateurMembres?: string
  

  constructor(data?: Partial<EvenementFormDTO>) {
    this.id = data?.id
    this.titreEvenement = data?.titreEvenement
    this.lieuEvenement = data?.lieuEvenement
    this.dateEvenement = data?.dateEvenement
    this.dateFin = data?.dateFin
    this.descriptions = data?.descriptions
    this.miniatureEvenement = data?.miniatureEvenement
    this.idvisibiliteVisibilites = data?.idvisibiliteVisibilites ?? ""
    
    this.idorganisateurMembres = data?.idorganisateurMembres ?? ""
    
  }

  static parse(data?: Partial<IEvenement> | IEvenement | null) {
    const instance = new EvenementFormDTO()
    instance.id = data?.id
    instance.titreEvenement = data?.titreEvenement
    instance.lieuEvenement = data?.lieuEvenement
    instance.dateEvenement = data?.dateEvenement
    instance.dateFin = data?.dateFin
    instance.descriptions = data?.descriptions
    instance.miniatureEvenement = data?.miniatureEvenement
    instance.idvisibiliteVisibilites = data?.idvisibiliteVisibilites?.getKeyValue()?.toString()
    
    instance.idorganisateurMembres = data?.idorganisateurMembres?.getKeyValue()?.toString()
    
    return instance
  }

  static parseList(data?: Evenement[] | null): EvenementFormDTO[] {
    if (!data || data.length === 0) return []
    return data.map((item) => EvenementFormDTO.parse(item))
  }

  async toEntity(): Promise<Partial<Evenement>> {
    const entity: Partial<Evenement> = new Evenement({
      id: this.id,
      
      titreEvenement: this.titreEvenement,
      
      lieuEvenement: this.lieuEvenement,
      
      dateEvenement: this.dateEvenement,
      
      dateFin: this.dateFin,
      
      descriptions: this.descriptions,
      
      miniatureEvenement: this.miniatureEvenement,
      
    })

    if (this.idvisibiliteVisibilites && this.idvisibiliteVisibilites.length > 0) {
      const related = await visibiliteService.getById(Number(this.idvisibiliteVisibilites));
      entity.idvisibiliteVisibilites = related.data as Visibilite;
    }
    if (this.idorganisateurMembres && this.idorganisateurMembres.length > 0) {
      const related = await membreService.getById(Number(this.idorganisateurMembres));
      entity.idorganisateurMembres = related.data as Membre;
    }
    return entity
  }

  static async toEntities(data?: EvenementFormDTO[] | null){
      const entities: Promise<Partial<Evenement>>[] = []
      data?.forEach(async (item) => {
        entities.push(item.toEntity())
      })
      return Promise.all(entities)
    }
}

