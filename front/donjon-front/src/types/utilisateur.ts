export type Role = 'MARCHAND' | 'AVENTURIER'

export interface Utilisateur {
  username: string
  roles: Role[]
}
