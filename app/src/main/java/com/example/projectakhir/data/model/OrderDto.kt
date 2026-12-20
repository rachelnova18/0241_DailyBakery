package com.example.projectakhir.data.model

import com.google.gson.annotations.SerializedName

data class CreateOrderItemRequest(
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("jumlah") val jumlah: Int
)

data class CreateOrderRequest(
    @SerializedName("id_schedule") val idSchedule: Int,
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("items") val items: List<CreateOrderItemRequest>
)

data class UpdateOrderStatusRequest(
    @SerializedName("status_pesanan") val statusPesanan: String? = null,
    @SerializedName("status_pembayaran") val statusPembayaran: String? = null
)

data class OrderItemResponse(
    @SerializedName("id_order_item") val idOrderItem: Int? = null,
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("nama_produk") val namaProduk: String? = null,
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("harga_satuan") val hargaSatuan: Double,
    @SerializedName("subtotal") val subtotal: Double
)

data class OrderResponse(
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("kode_invoice") val kodeInvoice: String,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("id_schedule") val idSchedule: Int,
    @SerializedName("total_harga") val totalHarga: Double,
    @SerializedName("catatan") val catatan: String? = null,
    @SerializedName("bukti_bayar_url") val buktiBayarUrl: String? = null,
    @SerializedName("status_pembayaran") val statusPembayaran: String,
    @SerializedName("status_pesanan") val statusPesanan: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("nama_batch") val namaBatch: String? = null,
    @SerializedName("tanggal_pengambilan") val tanggalPengambilan: String? = null,
    @SerializedName("nama_pembeli") val namaPembeli: String? = null,
    @SerializedName("no_hp_pembeli") val noHpPembeli: String? = null,
    @SerializedName("items") val items: List<OrderItemResponse> = emptyList()
)

data class OrderListApiResponse(
    @SerializedName("data") val data: List<OrderResponse>
)

data class OrderSingleApiResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: OrderResponse
)