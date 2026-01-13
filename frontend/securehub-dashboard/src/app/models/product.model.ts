
export interface Product {
    id: string;
    name: string;
    category: string;
    status: string;
    price?: number;
    description?: string;
    stockQuantity?: number;
}

export interface ProductsResponse {
    content: Product[];
    totalPages: number;
    currentPage: number;
    totalElements: number;
    pageSize: number;
}
