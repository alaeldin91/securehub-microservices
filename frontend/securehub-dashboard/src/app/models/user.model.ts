export interface User {

    id: string;
    name: string;
    email: string;
    password?: string;
    role: string;
    status: string;

    // Email validation properties
    emailValidating?: boolean;
    emailType?: string;

  }

  export interface loginRequest {

    email: string;
    password: string;

  }

 export interface loginResponse {

    id: string;
    name: string;
    email: string;
    role: string;
    status: string,
    token: string;
    createdAt: string;

}


export interface UsersResponse {
  content: User[];
  empty: boolean;
  first: boolean;
  last: boolean;
  number: number;
  numberOfElements: number;
  pageable: any;
  size: number;
  sort: any;
  totalElements: number;
  totalPages: number;
}
