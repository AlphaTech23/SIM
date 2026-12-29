import { BaseModel } from './BaseModel'
import { type EntitySearchField } from './EntityModel'

export interface IStatutEvenement {
  id?: number
  libelle?: string
}

export class StatutEvenement extends BaseModel implements IStatutEvenement {
  id?: number
  libelle?: string

  constructor(data?: Partial<IStatutEvenement>) {
    super()
    this.id = data?.id
    this.libelle = data?.libelle
  }

  static override getKey(): string {
    return 'id'
  }

  public override getKeyValue(): string {
    return String(this.id)
  }

  static override getReferenceKey(): string {
    return 'libelle'
  }

  public override getReferenceValue(): string {
    return String(this.libelle)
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
      key: 'libelle',
      label: 'Libelle',
      type: 'text',
      sortable: true,
      showInTable: true,
      showInFilter: true 
    },
  ]
}


export class StatutEvenementFormDTO {
  id?: number
  libelle?: string

  constructor(data?: Partial<StatutEvenementFormDTO>) {
    this.id = data?.id
    this.libelle = data?.libelle
  }

  static parse(data?: Partial<IStatutEvenement> | IStatutEvenement | null) {
    const instance = new StatutEvenementFormDTO()
    instance.id = data?.id
    instance.libelle = data?.libelle
    return instance
  }

  static parseList(data?: StatutEvenement[] | null): StatutEvenementFormDTO[] {
    if (!data || data.length === 0) return []
    return data.map((item) => StatutEvenementFormDTO.parse(item))
  }

  async toEntity(): Promise<Partial<StatutEvenement>> {
    const entity: Partial<StatutEvenement> = new StatutEvenement({
      id: this.id,
      
      libelle: this.libelle,
      
    })

    return entity
  }

  static async toEntities(data?: StatutEvenementFormDTO[] | null){
      const entities: Promise<Partial<StatutEvenement>>[] = []
      data?.forEach(async (item) => {
        entities.push(item.toEntity())
      })
      return Promise.all(entities)
    }
}

