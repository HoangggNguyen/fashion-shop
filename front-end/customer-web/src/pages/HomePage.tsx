import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { CatalogApiAdapter } from '@fashion/core';
import ProductCard from '../components/ProductCard';
import { demoProducts } from '../catalog';

const catalog = new CatalogApiAdapter();

export default function HomePage() {
  const { data } = useQuery({ queryKey: ['home-products'], queryFn: () => catalog.list({ page: 0, size: 4, sort: 'newest' }), retry: false });
  const products = data?.items?.length ? data.items.slice(0, 4) : demoProducts.slice(0, 4);
  return <main>
    <section className="hero">
      <div className="hero-image" />
      <div className="hero-copy"><p className="eyebrow">BỘ SƯU TẬP THU ĐÔNG 2026</p><h1><span>Mặc điều</span><span>bạn cảm thấy.</span></h1>
        <p className="hero-sub">Những thiết kế tinh giản, được tạo nên để đi cùng bạn qua mọi nhịp sống.</p>
        <Link to="/products" className="button button-dark">KHÁM PHÁ BỘ SƯU TẬP <span>↗</span></Link>
      </div>
      <div className="hero-caption"><span>01 / 04</span><span>Quiet forms. Lasting presence.</span></div>
    </section>
    <section className="editorial-strip"><span>CHẤT LIỆU CÓ CHỌN LỌC</span><i>✳</i><span>THIẾT KẾ TẠI SÀI GÒN</span><i>✳</i><span>MẶC LÂU HƠN, SỐNG NHIỀU HƠN</span></section>
    <section className="section collection-section"><div className="section-heading"><div><p className="eyebrow">ĐƯỢC CHỌN CHO BẠN</p><h2>Những món đồ<br />ở lại thật lâu.</h2></div><Link className="text-link" to="/products">XEM TẤT CẢ SẢN PHẨM <span>↗</span></Link></div>
      <div className="product-grid">{products.map((product, index) => <ProductCard key={product.id} product={product} index={index} />)}</div>
    </section>
    <section className="manifesto"><div className="manifesto-image" /><div className="manifesto-copy"><p className="eyebrow">ÉLAN — /eɪˈlɑːn/</p><h2>Phong cách<br />không cần<br /><em>lên tiếng.</em></h2><p>Chúng tôi tin vào tủ đồ ít hơn, chất lượng hơn. Mỗi đường cắt, mỗi chất vải đều có lý do để tồn tại.</p><Link to="/about" className="text-link">VỀ ÉLAN <span>↗</span></Link></div></section>
    <section className="newsletter"><p className="eyebrow">LÁ THƯ TỪ ÉLAN</p><h2>Một chút cảm hứng,<br />gửi riêng cho bạn.</h2><form onSubmit={(event) => event.preventDefault()}><input aria-label="Email của bạn" placeholder="Địa chỉ email của bạn" type="email"/><button type="submit">ĐĂNG KÝ ↗</button></form><small>Đăng ký để nhận 10% ưu đãi cho đơn đầu tiên.</small></section>
  </main>;
}
