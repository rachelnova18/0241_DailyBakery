package com.example.projectakhir.data.model

import com.google.gson.annotations.SerializedName

data class PoSchedule(
    @SerializedName("id_schedule") val idSchedule: Int,
    @SerializedName("nama_batch") val namaBatch: String,
    @SerializedName("batas_pemesanan") val batasPemesanan: String,
    @SerializedName("tanggal_pengambilan") val tanggalPengambilan: String,
    @SerializedName("kuota_maksimal") val kuotaMaksimal: Int,
    @SerializedName("kuota_terisi") val kuotaTerisi: Int,
    @SerializedName("status_po") val statusPo: String // OPEN, FULL, CLOSED
)

data class Order(
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("kode_invoice") val kodeInvoice: String,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("id_schedule") val idSchedule: Int,
    @SerializedName("total_harga") val totalHarga: Double,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("bukti_bayar_url") val buktiBayarUrl: String?,
    @SerializedName("status_pembayaran") val statusPembayaran: String,
    @SerializedName("status_pesanan") val statusPesanan: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("items") val items: List<OrderItem> = emptyList()
)

data class OrderItem(
    @SerializedName("id_order_item") val idOrderItem: Int,
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("harga_satuan") val hargaSatuan: Double,
    @SerializedName("subtotal") val subtotal: Double
)

data class Review(
    @SerializedName("id_review") val idReview: Int,
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("rating") val rating: Int,
    @SerializedName("komentar") val komentar: String?,
    @SerializedName("created_at") val createdAt: String
)