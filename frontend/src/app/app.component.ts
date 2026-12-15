import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Categoria, Producto, Cliente, Movil, Pedido, Despacho } from './services/api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html'
})
export class AppComponent {
  logged = !!localStorage.getItem('sefer_token');
  username = 'admin';
  password = 'Sefer2026*';
  nombre = 'Administrador SEFER';
  section = 'dashboard';
  error = '';
  success = '';

  productos: Producto[] = [];
  alertas: Producto[] = [];
  categorias: Categoria[] = [];
  clientes: Cliente[] = [];
  moviles: Movil[] = [];
  pedidos: Pedido[] = [];
  despachos: Despacho[] = [];
  movimientos: any[] = [];
  dashboard: any = {};

  editingId: number | null = null;
  editingCategoryId: number | null = null;
  editingClientId: number | null = null;
  editingMovilId: number | null = null;

  productForm: Producto = this.emptyProduct();
  categoryForm: Categoria = this.emptyCategory();
  clientForm: Cliente = this.emptyClient();
  movilForm: Movil = this.emptyMovil();

  orderForm: any = { clienteId: null, observacion: '', productoId: null, cantidad: 1, items: [] as any[] };
  dispatchForm: any = { pedidoId: null, movilId: null, observacion: '' };
  stockForm: any = { productoId: null, tipo: 'ENTRADA', cantidad: 1, motivo: '' };

  constructor(private api: ApiService) {
    if (this.logged) this.loadAll();
  }

  emptyProduct(): Producto {
    return {
      codigo: '', nombre: '', marca: '', presentacion: '',
      precioCompra: 0, precioVenta: 0, stock: 0, stockMinimo: 5,
      activo: true, categoria: { id: 1 }
    };
  }

  emptyCategory(): Categoria {
    return { nombre: '', descripcion: '', activo: true };
  }

  emptyClient(): Cliente {
    return { razonSocial: '', documento: '', telefono: '', direccion: '', distrito: '', referencia: '', activo: true };
  }

  emptyMovil(): Movil {
    return { placa: '', descripcion: '', conductor: '', estado: 'DISPONIBLE' };
  }

  login() {
    this.error = '';
    if (!this.username.trim() || !this.password.trim()) {
      this.error = 'Debe ingresar usuario y contraseña.';
      return;
    }
    this.api.login(this.username, this.password).subscribe({
      next: r => {
        localStorage.setItem('sefer_token', r.token);
        this.nombre = r.nombre || 'Administrador SEFER';
        this.logged = true;
        this.loadAll();
      },
      error: e => {
        this.error = e?.error?.message || 'No se pudo iniciar sesión. Verifica el backend y las credenciales.';
      }
    });
  }

  logout() {
    localStorage.removeItem('sefer_token');
    this.logged = false;
  }

  loadAll() {
    this.loadDashboard();
    this.loadProducts();
    this.loadCategories();
    this.loadClients();
    this.loadMoviles();
    this.loadOrders();
    this.loadDispatches();
    this.loadMovements();
  }

  loadDashboard() { this.api.dashboard().subscribe({ next: r => this.dashboard = r, error: e => this.handleAuthError(e) }); }
  loadProducts() {
    this.api.productos().subscribe({ next: r => this.productos = r, error: e => this.fail(e) });
    this.api.alertas().subscribe({ next: r => this.alertas = r, error: () => {} });
  }
  loadCategories() { this.api.categorias().subscribe({ next: r => this.categorias = r, error: e => this.fail(e) }); }
  loadClients() { this.api.clientes().subscribe({ next: r => this.clientes = r, error: e => this.fail(e) }); }
  loadMoviles() { this.api.moviles().subscribe({ next: r => this.moviles = r, error: e => this.handleAuthError(e) }); }
  loadOrders() { this.api.pedidos().subscribe({ next: r => this.pedidos = r, error: e => this.handleAuthError(e) }); }
  loadDispatches() { this.api.despachos().subscribe({ next: r => this.despachos = r, error: e => this.handleAuthError(e) }); }
  loadMovements() { this.api.movimientosStock().subscribe({ next: r => this.movimientos = r, error: e => this.handleAuthError(e) }); }

  handleAuthError(e: any) {
    if (e?.status === 401) {
      this.logout();
      this.error = 'Tu sesión expiró. Vuelve a iniciar sesión.';
    }
  }

  fail(e: any) {
    this.handleAuthError(e);
    if (this.logged) {
      this.error = e?.error?.message || 'No se pudo completar la operación. Revisa los datos y la conexión.';
    }
  }

  go(s: string) {
    this.section = s;
    this.error = '';
    this.success = '';
    this.loadAll();
  }

  // Productos
  newProduct() {
    this.editingId = null;
    this.productForm = this.emptyProduct();
    this.productForm.categoria.id = this.categorias[0]?.id || 1;
  }
  editProduct(p: Producto) {
    this.editingId = p.id || null;
    this.productForm = { ...p, categoria: { id: p.categoria?.id || 1 } };
  }
  saveProduct() {
    this.error = '';
    const op = this.editingId
      ? this.api.actualizarProducto(this.editingId, this.productForm)
      : this.api.crearProducto(this.productForm);
    op.subscribe({
      next: () => {
        this.success = 'Producto guardado.';
        this.newProduct();
        this.loadProducts();
        this.loadDashboard();
      },
      error: e => this.fail(e)
    });
  }
  removeProduct(id?: number) {
    if (id && confirm('¿Eliminar este producto?')) {
      this.api.eliminarProducto(id).subscribe({
        next: () => {
          this.success = 'Producto eliminado.';
          this.loadProducts();
          this.loadDashboard();
        },
        error: e => this.fail(e)
      });
    }
  }

  // Categorías
  newCategory() {
    this.editingCategoryId = null;
    this.categoryForm = this.emptyCategory();
  }
  editCategory(c: Categoria) {
    this.editingCategoryId = c.id || null;
    this.categoryForm = { ...c };
  }
  saveCategory() {
    this.error = '';
    const op = this.editingCategoryId
      ? this.api.actualizarCategoria(this.editingCategoryId, this.categoryForm)
      : this.api.crearCategoria(this.categoryForm);
    op.subscribe({
      next: () => {
        this.success = 'Categoría guardada.';
        this.newCategory();
        this.loadCategories();
      },
      error: e => this.fail(e)
    });
  }
  removeCategory(id?: number) {
    if (id && confirm('¿Eliminar esta categoría?')) {
      this.api.eliminarCategoria(id).subscribe({
        next: () => {
          this.success = 'Categoría eliminada.';
          this.loadCategories();
        },
        error: e => this.fail(e)
      });
    }
  }

  // Clientes
  newClient() { this.editingClientId = null; this.clientForm = this.emptyClient(); }
  editClient(c: Cliente) { this.editingClientId = c.id || null; this.clientForm = { ...c }; }
  saveClient() {
    this.error = '';
    const op = this.editingClientId
      ? this.api.actualizarCliente(this.editingClientId, this.clientForm)
      : this.api.crearCliente(this.clientForm);
    op.subscribe({
      next: () => {
        this.success = 'Cliente guardado.';
        this.newClient();
        this.loadClients();
        this.loadDashboard();
      },
      error: e => this.fail(e)
    });
  }
  removeClient(id?: number) {
    if (id && confirm('¿Eliminar este cliente?')) {
      this.api.eliminarCliente(id).subscribe({
        next: () => {
          this.success = 'Cliente eliminado.';
          this.loadClients();
          this.loadDashboard();
        },
        error: e => this.fail(e)
      });
    }
  }

  // Móviles
  newMovil() { this.editingMovilId = null; this.movilForm = this.emptyMovil(); }
  editMovil(m: Movil) { this.editingMovilId = m.id || null; this.movilForm = { ...m }; }
  saveMovil() {
    this.error = '';
    const op = this.editingMovilId
      ? this.api.actualizarMovil(this.editingMovilId, this.movilForm)
      : this.api.crearMovil(this.movilForm);
    op.subscribe({
      next: () => {
        this.success = 'Móvil guardado.';
        this.newMovil();
        this.loadMoviles();
        this.loadDashboard();
      },
      error: e => this.fail(e)
    });
  }
  removeMovil(id?: number) {
    if (id && confirm('¿Eliminar este móvil?')) {
      this.api.eliminarMovil(id).subscribe({
        next: () => {
          this.success = 'Móvil eliminado.';
          this.loadMoviles();
          this.loadDashboard();
        },
        error: e => this.fail(e)
      });
    }
  }

  // Pedidos
  addOrderItem() {
    const p = this.productos.find(x => x.id === Number(this.orderForm.productoId));
    const q = Number(this.orderForm.cantidad);
    if (!p || q < 1) {
      this.error = 'Selecciona un producto y una cantidad válida.';
      return;
    }
    if (q > p.stock) {
      this.error = 'La cantidad supera el stock disponible.';
      return;
    }
    const existing = this.orderForm.items.find((x: any) => x.productoId === p.id);
    if (existing) {
      if (existing.cantidad + q > p.stock) {
        this.error = 'La cantidad total supera el stock.';
        return;
      }
      existing.cantidad += q;
    } else {
      this.orderForm.items.push({ productoId: p.id, nombre: p.nombre, precio: p.precioVenta, cantidad: q });
    }
    this.orderForm.cantidad = 1;
    this.error = '';
  }

  removeOrderItem(i: number) { this.orderForm.items.splice(i, 1); }

  get orderTotal() {
    return this.orderForm.items.reduce((s: number, x: any) => s + x.precio * x.cantidad, 0);
  }

  saveOrder() {
    this.error = '';
    if (!this.orderForm.clienteId || !this.orderForm.items.length) {
      this.error = 'Selecciona un cliente y agrega productos.';
      return;
    }
    const payload = {
      clienteId: Number(this.orderForm.clienteId),
      observacion: this.orderForm.observacion,
      items: this.orderForm.items.map((x: any) => ({ productoId: x.productoId, cantidad: x.cantidad }))
    };
    this.api.crearPedido(payload).subscribe({
      next: () => {
        this.success = 'Pedido registrado y stock actualizado.';
        this.orderForm = { clienteId: null, observacion: '', productoId: null, cantidad: 1, items: [] };
        this.loadAll();
      },
      error: e => this.fail(e)
    });
  }

  // Despachos
  get pedidosSinDespacho() {
    const used = new Set(this.despachos.filter(d => d.estado !== 'CANCELADO').map(d => d.pedidoId));
    return this.pedidos.filter(p => !used.has(p.id) && ['REGISTRADO', 'PENDIENTE_DESPACHO'].includes(p.estado));
  }

  esDespachoCerrado(estado: string): boolean {
    return estado === 'ENTREGADO' || estado === 'CANCELADO';
  }

  estadosDisponiblesDespacho(estadoActual: string): { valor: string; etiqueta: string }[] {
    if (estadoActual === 'PENDIENTE') {
      return [
        { valor: 'PENDIENTE', etiqueta: 'Pendiente' },
        { valor: 'EN_RUTA', etiqueta: 'En ruta' },
        { valor: 'CANCELADO', etiqueta: 'Cancelado' }
      ];
    }
    if (estadoActual === 'EN_RUTA') {
      return [
        { valor: 'EN_RUTA', etiqueta: 'En ruta' },
        { valor: 'ENTREGADO', etiqueta: 'Entregado' },
        { valor: 'CANCELADO', etiqueta: 'Cancelado' }
      ];
    }
    return [{ valor: estadoActual, etiqueta: estadoActual === 'ENTREGADO' ? 'Entregado' : 'Cancelado' }];
  }

  saveDispatch() {
    this.error = '';
    if (!this.dispatchForm.pedidoId || !this.dispatchForm.movilId) {
      this.error = 'Selecciona un pedido y un móvil.';
      return;
    }
    this.api.crearDespacho({
      pedidoId: Number(this.dispatchForm.pedidoId),
      movilId: Number(this.dispatchForm.movilId),
      observacion: this.dispatchForm.observacion
    }).subscribe({
      next: () => {
        this.success = 'Despacho asignado.';
        this.dispatchForm = { pedidoId: null, movilId: null, observacion: '' };
        this.loadAll();
      },
      error: e => this.fail(e)
    });
  }

  updateDispatch(d: Despacho, nuevoEstado: string) {
    this.error = '';
    this.api.cambiarEstadoDespacho(d.id, nuevoEstado, d.observacion || '').subscribe({
      next: () => {
        this.success = 'Estado del despacho actualizado.';
        this.loadAll();
      },
      error: x => {
        this.fail(x);
        this.loadDispatches();
      }
    });
  }

  // Almacén
  saveStock() {
    this.error = '';
    if (!this.stockForm.productoId || Number(this.stockForm.cantidad) < 1) {
      this.error = 'Selecciona un producto y una cantidad mayor que cero.';
      return;
    }
    if (!this.stockForm.motivo || !this.stockForm.motivo.trim()) {
      this.error = 'Ingresa el motivo del movimiento.';
      return;
    }
    this.api.crearMovimientoStock({
      ...this.stockForm,
      productoId: Number(this.stockForm.productoId),
      cantidad: Number(this.stockForm.cantidad),
      motivo: this.stockForm.motivo.trim()
    }).subscribe({
      next: () => {
        this.success = 'Movimiento registrado y stock actualizado.';
        this.stockForm = { productoId: null, tipo: 'ENTRADA', cantidad: 1, motivo: '' };
        this.loadProducts();
        this.loadMovements();
        this.loadDashboard();
      },
      error: e => this.fail(e)
    });
  }

  printDispatch(d: Despacho) {
    const w = window.open('', '_blank', 'width=800,height=700');
    if (!w) return;
    w.document.write(`<html><head><title>Comprobante de despacho SEFER</title><style>body{font-family:Arial;padding:35px;color:#183447}h1{margin-bottom:4px}.line{border-bottom:1px solid #ddd;padding:10px 0}.muted{color:#667}</style></head><body><h1>SEFER+ · Comprobante de despacho</h1><p>Documento académico de demostración</p><div class="line"><b>Despacho:</b> ${d.id} &nbsp; <b>Pedido:</b> ${d.pedidoId}</div><div class="line"><b>Cliente:</b> ${d.cliente}</div><div class="line"><b>Dirección:</b> ${d.direccion}, ${d.distrito}</div><div class="line"><b>Vehículo:</b> ${d.placa} &nbsp; <b>Conductor:</b> ${d.conductor || 'No asignado'}</div><div class="line"><b>Estado:</b> ${d.estado}</div><div class="line"><b>Fecha asignación:</b> ${new Date(d.fechaAsignacion).toLocaleString()}</div><h2>Detalle del pedido</h2><table width="100%" cellspacing="0" cellpadding="8"><thead><tr><th align="left">Producto</th><th>Cantidad</th><th>Precio unitario</th><th>Subtotal</th></tr></thead><tbody>${(d.detalles || []).map((x: any) => '<tr><td>' + x.producto + '</td><td align="center">' + x.cantidad + '</td><td align="right">S/ ' + Number(x.precioUnitario).toFixed(2) + '</td><td align="right">S/ ' + Number(x.subtotal).toFixed(2) + '</td></tr>').join('')}</tbody></table><h2>Total del pedido: S/ ${Number(d.total).toFixed(2)}</h2><p><b>Hora de salida:</b> ${d.horaSalida ? new Date(d.horaSalida).toLocaleString() : 'Pendiente'} &nbsp; <b>Hora de entrega:</b> ${d.horaEntrega ? new Date(d.horaEntrega).toLocaleString() : 'Pendiente'}</p><p class="muted">La ubicación GPS en tiempo real no forma parte de esta versión.</p><script>window.print()<\/script></body></html>`);
    w.document.close();
  }
}
