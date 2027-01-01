import { BaseModel } from './BaseModel'
import { type EntitySearchField } from './EntityModel'

export interface IVisibilite {
  id?: number
  libelle?: string
}

export class Visibilite extends BaseModel implements IVisibilite {
  id?: number
  libelle?: string

  constructor(data?: Partial<IVisibilite>) {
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


export class VisibiliteFormDTO {
  id?: number
  libelle?: string

  constructor(data?: Partial<VisibiliteFormDTO>) {
    this.id = data?.id
    this.libelle = data?.libelle
  }

  static parse(data?: Partial<IVisibilite> | IVisibilite | null) {
    const instance = new VisibiliteFormDTO()
    instance.id = data?.id
    instance.libelle = data?.libelle
    return instance
  }

  static parseList(data?: Visibilite[] | null): VisibiliteFormDTO[] {
    if (!data || data.length === 0) return []
    return data.map((item) => VisibiliteFormDTO.parse(item))
  }

  async toEntity(): Promise<Partial<Visibilite>> {
    const entity: Partial<Visibilite> = new Visibilite({
      id: this.id,
      
      libelle: this.libelle,
      
    })

    return entity
  }

  static async toEntities(data?: VisibiliteFormDTO[] | null){
      const entities: Promise<Partial<Visibilite>>[] = []
      data?.forEach(async (item) => {
        entities.push(item.toEntity())
      })
      return Promise.all(entities)
    }
}

