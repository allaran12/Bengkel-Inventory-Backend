package com.bengkel.inventory.module.report.service;

import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.report.dto.PriceHistoryReportRow;
import com.bengkel.inventory.module.report.dto.ProfitReportRow;
import com.bengkel.inventory.module.report.dto.PurchaseReportRow;
import com.bengkel.inventory.module.report.dto.SaleReportRow;
import com.bengkel.inventory.module.report.dto.StockReportRow;
import com.bengkel.inventory.module.report.repository.ReportRepository;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {
    private static final String STOCK_SELECT = "select p.id product_id,p.kode_barang,p.nama_barang,c.nama_kategori,p.satuan,p.harga_beli,p.harga_jual,p.stok,p.stok_minimum,case when p.stok=0 then 'OUT' when p.stok<=p.stok_minimum then 'LOW' else 'SAFE' end stock_status,p.status from products p join categories c on c.id=p.category_id";
    private static final String PURCHASE_SELECT = "select p.id,p.nomor_transaksi,p.tanggal,s.nama_supplier,(select coalesce(sum(d.jumlah),0) from purchase_details d where d.purchase_id=p.id) jumlah_barang,p.total,p.status from purchases p join suppliers s on s.id=p.supplier_id";
    private static final String SALE_SELECT = "select s.id,s.nomor_transaksi,s.tanggal,(select coalesce(sum(d.jumlah),0) from sale_details d where d.sale_id=s.id) jumlah_barang,s.total,s.status from sales s";
    private static final String PROFIT_SELECT = "select s.id,s.nomor_transaksi,s.tanggal,s.total,s.total_modal,s.total_keuntungan from sales s";
    private static final String PRICE_SELECT = "select h.id,h.product_id,p.kode_barang,p.nama_barang,h.tipe_harga,h.harga_lama,h.harga_baru,h.tanggal,pu.nomor_transaksi,s.nama_supplier,u.username from price_histories h join products p on p.id=h.product_id left join purchases pu on pu.id=h.sumber_id left join suppliers s on s.id=pu.supplier_id left join users u on u.id=coalesce(pu.created_by,(select a.user_id from audit_logs a where a.entitas='products' and a.entitas_id=p.id and a.aksi='PRICE_CHANGE' and a.waktu<=h.tanggal order by a.waktu desc,a.id desc limit 1))";
    private final ReportRepository repository;

    public ReportServiceImpl(ReportRepository repository) { this.repository = repository; }

    @Override public PageResponse<StockReportRow> stock(LocalDate a,LocalDate b,Long p,Long c,Long s,String ss,String status,int page,int size,String sort) {
        Filter f=filter("stock",a,b,p,c,s,null,ss,status); return page(STOCK_SELECT,f,page,size,sort,Map.of("namaBarang","p.nama_barang","kodeBarang","p.kode_barang","stok","p.stok","stokMinimum","p.stok_minimum"),(rs,n)->new StockReportRow(rs.getLong("product_id"),rs.getString("kode_barang"),rs.getString("nama_barang"),rs.getString("nama_kategori"),rs.getString("satuan"),rs.getBigDecimal("harga_beli"),rs.getBigDecimal("harga_jual"),rs.getInt("stok"),rs.getInt("stok_minimum"),rs.getString("stock_status"),rs.getString("status")));
    }
    @Override public PageResponse<PurchaseReportRow> purchases(LocalDate a,LocalDate b,Long p,Long c,Long s,String t,int page,int size,String sort) {
        Filter f=filter("purchases",a,b,p,c,s,t,null,null); return page(PURCHASE_SELECT,f,page,size,sort,Map.of("tanggal","p.tanggal","total","p.total","nomorTransaksi","p.nomor_transaksi"),(rs,n)->new PurchaseReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getString("nama_supplier"),rs.getInt("jumlah_barang"),rs.getBigDecimal("total"),rs.getString("status")));
    }
    @Override public PageResponse<SaleReportRow> sales(LocalDate a,LocalDate b,Long p,Long c,Long s,String t,int page,int size,String sort) {
        Filter f=filter("sales",a,b,p,c,s,t,null,null); return page(SALE_SELECT,f,page,size,sort,Map.of("tanggal","s.tanggal","total","s.total","nomorTransaksi","s.nomor_transaksi"),(rs,n)->new SaleReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getInt("jumlah_barang"),rs.getBigDecimal("total"),rs.getString("status")));
    }
    @Override public PageResponse<ProfitReportRow> profit(LocalDate a,LocalDate b,Long p,Long c,Long s,String t,int page,int size,String sort) {
        Filter f=filter("sales",a,b,p,c,s,t,null,null); return page(PROFIT_SELECT,f,page,size,sort,Map.of("tanggal","s.tanggal","total","s.total","totalModal","s.total_modal","totalKeuntungan","s.total_keuntungan","nomorTransaksi","s.nomor_transaksi"),(rs,n)->new ProfitReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getBigDecimal("total"),rs.getBigDecimal("total_modal"),rs.getBigDecimal("total_keuntungan")));
    }
    @Override public PageResponse<PriceHistoryReportRow> priceHistories(LocalDate a,LocalDate b,Long p,Long c,Long s,String t,int page,int size,String sort) {
        Filter f=filter("prices",a,b,p,c,s,t,null,null); return page(PRICE_SELECT,f,page,size,sort,Map.of("tanggal","h.tanggal","kodeBarang","p.kode_barang","hargaBaru","h.harga_baru"),(rs,n)->new PriceHistoryReportRow(rs.getLong("id"),rs.getLong("product_id"),rs.getString("kode_barang"),rs.getString("nama_barang"),rs.getString("tipe_harga"),rs.getBigDecimal("harga_lama"),rs.getBigDecimal("harga_baru"),dateTime(rs.getTimestamp("tanggal")),rs.getString("nomor_transaksi"),rs.getString("nama_supplier"),rs.getString("username")));
    }

    @Override public String exportStock(LocalDate a,LocalDate b,Long p,Long c,Long s,String ss,String status) { Filter f=filter("stock",a,b,p,c,s,null,ss,status); return csv(all(STOCK_SELECT,f,(rs,n)->new StockReportRow(rs.getLong("product_id"),rs.getString("kode_barang"),rs.getString("nama_barang"),rs.getString("nama_kategori"),rs.getString("satuan"),rs.getBigDecimal("harga_beli"),rs.getBigDecimal("harga_jual"),rs.getInt("stok"),rs.getInt("stok_minimum"),rs.getString("stock_status"),rs.getString("status")),"p.nama_barang"),StockReportRow.class); }
    @Override public String exportPurchases(LocalDate a,LocalDate b,Long p,Long c,Long s,String t) { Filter f=filter("purchases",a,b,p,c,s,t,null,null); return csv(all(PURCHASE_SELECT,f,(rs,n)->new PurchaseReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getString("nama_supplier"),rs.getInt("jumlah_barang"),rs.getBigDecimal("total"),rs.getString("status")),"p.tanggal"),PurchaseReportRow.class); }
    @Override public String exportSales(LocalDate a,LocalDate b,Long p,Long c,Long s,String t) { Filter f=filter("sales",a,b,p,c,s,t,null,null); return csv(all(SALE_SELECT,f,(rs,n)->new SaleReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getInt("jumlah_barang"),rs.getBigDecimal("total"),rs.getString("status")),"s.tanggal"),SaleReportRow.class); }
    @Override public String exportProfit(LocalDate a,LocalDate b,Long p,Long c,Long s,String t) { Filter f=filter("sales",a,b,p,c,s,t,null,null); return csv(all(PROFIT_SELECT,f,(rs,n)->new ProfitReportRow(rs.getLong("id"),rs.getString("nomor_transaksi"),dateTime(rs.getTimestamp("tanggal")),rs.getBigDecimal("total"),rs.getBigDecimal("total_modal"),rs.getBigDecimal("total_keuntungan")),"s.tanggal"),ProfitReportRow.class); }
    @Override public String exportPriceHistories(LocalDate a,LocalDate b,Long p,Long c,Long s,String t) { Filter f=filter("prices",a,b,p,c,s,t,null,null); return csv(all(PRICE_SELECT,f,(rs,n)->new PriceHistoryReportRow(rs.getLong("id"),rs.getLong("product_id"),rs.getString("kode_barang"),rs.getString("nama_barang"),rs.getString("tipe_harga"),rs.getBigDecimal("harga_lama"),rs.getBigDecimal("harga_baru"),dateTime(rs.getTimestamp("tanggal")),rs.getString("nomor_transaksi"),rs.getString("nama_supplier"),rs.getString("username")),"h.tanggal"),PriceHistoryReportRow.class); }

    private <T> PageResponse<T> page(String select,Filter f,int page,int size,String sort,Map<String,String> whitelist,RowMapper<T> mapper) {
        validatePage(page,size); MapSqlParameterSource params=f.params();
        String[] parts=(sort==null||sort.isBlank()?"tanggal,desc":sort).split(",",-1); String column=whitelist.getOrDefault(parts[0],null);
        if(column==null||parts.length>2||parts.length==2&&!parts[1].equalsIgnoreCase("asc")&&!parts[1].equalsIgnoreCase("desc")) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Pengurutan laporan tidak valid");
        String direction=parts.length==2?parts[1].toLowerCase(Locale.ROOT):"desc"; String order=column+" "+direction;
        return repository.page(select,f.where(),params,mapper,order,parts[0]+","+direction,page,size);
    }
    private <T> List<T> all(String select,Filter f,RowMapper<T> mapper,String order) { return repository.all(select,f.where(),f.params(),mapper,order); }
    private void validatePage(int page,int size) { if(page<0||size<1||size>100) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Halaman laporan tidak valid"); }
    private Filter filter(String kind,LocalDate start,LocalDate end,Long product,Long category,Long supplier,String type,String stockStatus,String status) {
        if(start!=null&&end!=null&&end.isBefore(start)) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Periode tanggal tidak valid");
        if(stockStatus!=null&&!stockStatus.isBlank()&&!List.of("SAFE","LOW","OUT").contains(stockStatus.toUpperCase(Locale.ROOT))) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Status stok tidak valid");
        if(status!=null&&!status.isBlank()&&!List.of("ACTIVE","INACTIVE","ALL").contains(status.toUpperCase(Locale.ROOT))) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Status barang tidak valid");
        return new Filter(kind,start,end,product,category,supplier,type,stockStatus,status);
    }
    private LocalDateTime dateTime(Timestamp value) { return value==null?null:value.toLocalDateTime(); }
    private <T> String csv(List<T> rows,Class<T> type) {
        var components=type.getRecordComponents(); StringBuilder out=new StringBuilder();
        for(int i=0;i<components.length;i++){if(i>0)out.append(',');out.append(escape(components[i].getName()));} out.append("\r\n");
        for(T row:rows){for(int i=0;i<components.length;i++){if(i>0)out.append(',');try{Object value=components[i].getAccessor().invoke(row);out.append(escape(value==null?"":value.toString()));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}out.append("\r\n");}
        return out.toString();
    }
    private String escape(String value) {
        String safe=value==null?"":value;
        int first=0; while(first<safe.length()&&Character.isWhitespace(safe.charAt(first))) first++;
        if (first<safe.length() && "=+-@".indexOf(safe.charAt(first)) >= 0) safe="'"+safe;
        return '"'+safe.replace("\"","\"\"")+'"';
    }
    private record Filter(String kind,LocalDate start,LocalDate end,Long product,Long category,Long supplier,String type,String stockStatus,String status) {
        String where(){StringBuilder w=new StringBuilder(" where 1=1"); if(start!=null&&dateColumn()!=null)w.append(" and ").append(dateColumn()).append(" >= :startDate"); if(end!=null&&dateColumn()!=null)w.append(" and ").append(dateColumn()).append(" < :endDate"); if(product!=null)w.append(" and ").append(productExists()); if(category!=null)w.append(" and ").append(categoryExists()); if(supplier!=null)w.append(" and ").append(supplierExists()); if(type!=null&&!type.isBlank())w.append(" and ").append(typeColumn()).append(" = :type"); if(stockStatus!=null&&!stockStatus.isBlank())w.append(" and case when p.stok=0 then 'OUT' when p.stok<=p.stok_minimum then 'LOW' else 'SAFE' end = :stockStatus"); if(status!=null&&!status.isBlank()&&!status.equalsIgnoreCase("ALL")&&kind.equals("stock"))w.append(" and p.status = :status"); return w.toString();}
        String dateColumn(){return switch(kind){case "purchases"->"p.tanggal";case "sales"->"s.tanggal";case "prices"->"h.tanggal";default->null;};}
        String productExists(){return switch(kind){case "purchases"->"exists(select 1 from purchase_details fd where fd.purchase_id=p.id and fd.product_id=:productId)";case "sales"->"exists(select 1 from sale_details fd where fd.sale_id=s.id and fd.product_id=:productId)";case "prices"->"h.product_id=:productId";default->"p.id=:productId";};}
        String categoryExists(){return switch(kind){case "purchases"->"exists(select 1 from purchase_details fd join products fp on fp.id=fd.product_id where fd.purchase_id=p.id and fp.category_id=:categoryId)";case "sales"->"exists(select 1 from sale_details fd join products fp on fp.id=fd.product_id where fd.sale_id=s.id and fp.category_id=:categoryId)";case "prices"->"p.category_id=:categoryId";default->"p.category_id=:categoryId";};}
        String supplierExists(){return switch(kind){case "purchases"->"p.supplier_id=:supplierId";case "sales"->"exists(select 1 from sale_details fd join purchase_details pd on pd.product_id=fd.product_id join purchases pp on pp.id=pd.purchase_id where fd.sale_id=s.id and pp.supplier_id=:supplierId)";case "prices"->"s.id=:supplierId";default->"exists(select 1 from purchase_details pd join purchases pp on pp.id=pd.purchase_id where pd.product_id=p.id and pp.supplier_id=:supplierId)";};}
        String typeColumn(){return switch(kind){case "prices"->"h.tipe_harga";case "purchases"->"p.status";case "sales"->"s.status";default->"p.status";};}
        MapSqlParameterSource params(){return new MapSqlParameterSource().addValue("startDate",start).addValue("endDate",end==null?null:end.plusDays(1)).addValue("productId",product).addValue("categoryId",category).addValue("supplierId",supplier).addValue("type",type).addValue("stockStatus",stockStatus==null?null:stockStatus.toUpperCase(Locale.ROOT)).addValue("status",status==null?null:status.toUpperCase(Locale.ROOT));}
    }
}
