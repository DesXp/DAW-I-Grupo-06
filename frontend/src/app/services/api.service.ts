import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Categoria {
  id?: number;
  nombre: string;
  descripcion: string;
  activo?: boolean;
}

export interface Producto {
  id?: number;
  codigo: string;
  nombre: string;
  marca: string;
  presentacion: string;
  precioCompra: number;
  precioVenta: number;
  stock: number;
  stockMinimo: number;
  activo?: boolean;
  categoria: { id: number; nombre?: string };
}

export interface Cliente {
  id?: number;
  razonSocial: string;
  documento: string;
  telefono: string;
  direccion: string;
  distrito: string;
  referencia: string;
  activo?: boolean;
}

export interface Movil {
  id?: number;
  placa: string;
  descripcion: string;
  conductor: string;
  estado: string;
}

export interface Pedido {
  id: number;
  clienteId: number;
  cliente: string;
  telefono: string;
  direccion: string;
  distrito: string;
  fecha: string;
  estado: string;
  total: number;
  observacion: string;
  detalles: any[];
}

export interface Despacho {
  id: number;
  pedidoId: number;
  cliente: string;
  direccion: string;
  distrito: string;
  total: number;
  movilId: number;
  placa: string;
  conductor: string;
  fechaAsignacion: string;
  horaSalida: string | null;
  horaEntrega: string | null;
  estado: string;
  observacion: string;
  detalles: any[];
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<any> {
    return this.http.post(`${this.base}/auth/login`, { username, password });
  }

  productos(): Observable<Producto[]> { return this.http.get<Producto[]>(`${this.base}/productos`); }
  crearProducto(p: Producto) { return this.http.post<Producto>(`${this.base}/productos`, p); }
  actualizarProducto(id: number, p: Producto) { return this.http.put<Producto>(`${this.base}/productos/${id}`, p); }
  eliminarProducto(id: number) { return this.http.delete<void>(`${this.base}/productos/${id}`); }
  alertas() { return this.http.get<Producto[]>(`${this.base}/productos/alertas`); }

  categorias(): Observable<Categoria[]> { return this.http.get<Categoria[]>(`${this.base}/categorias`); }
  crearCategoria(c: Categoria) { return this.http.post<Categoria>(`${this.base}/categorias`, c); }
  actualizarCategoria(id: number, c: Categoria) { return this.http.put<Categoria>(`${this.base}/categorias/${id}`, c); }
  eliminarCategoria(id: number) { return this.http.delete<void>(`${this.base}/categorias/${id}`); }

  clientes(): Observable<Cliente[]> { return this.http.get<Cliente[]>(`${this.base}/clientes`); }
  crearCliente(c: Cliente) { return this.http.post<Cliente>(`${this.base}/clientes`, c); }
  actualizarCliente(id: number, c: Cliente) { return this.http.put<Cliente>(`${this.base}/clientes/${id}`, c); }
  eliminarCliente(id: number) { return this.http.delete<void>(`${this.base}/clientes/${id}`); }

  moviles(): Observable<Movil[]> { return this.http.get<Movil[]>(`${this.base}/moviles`); }
  crearMovil(m: Movil) { return this.http.post<Movil>(`${this.base}/moviles`, m); }
  actualizarMovil(id: number, m: Movil) { return this.http.put<Movil>(`${this.base}/moviles/${id}`, m); }
  eliminarMovil(id: number) { return this.http.delete<void>(`${this.base}/moviles/${id}`); }

  pedidos(): Observable<Pedido[]> { return this.http.get<Pedido[]>(`${this.base}/pedidos`); }
  crearPedido(p: any) { return this.http.post<Pedido>(`${this.base}/pedidos`, p); }

  despachos(): Observable<Despacho[]> { return this.http.get<Despacho[]>(`${this.base}/despachos`); }
  crearDespacho(d: any) { return this.http.post<Despacho>(`${this.base}/despachos`, d); }
  cambiarEstadoDespacho(id: number, estado: string, observacion = '') {
    return this.http.put<Despacho>(`${this.base}/despachos/${id}/estado`, { estado, observacion });
  }

  movimientosStock() { return this.http.get<any[]>(`${this.base}/stock/movimientos`); }
  crearMovimientoStock(m: any) { return this.http.post<any>(`${this.base}/stock/movimientos`, m); }

  dashboard() { return this.http.get<any>(`${this.base}/dashboard`); }
}
