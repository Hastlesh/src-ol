# -*- coding: utf-8 -*-
"""Bir kerelik düzeltme: doğru cevabın 'en uzun şık' olarak göze battığı sorularda
yanlış şıkları (çeldiricileri) doğru cevap kadar ayrıntılı ve inandırıcı yapar; bazı doğru cevapları kısaltır.
Anahtar: (dosya, sıra) → yeni şıklar (ilk şık doğru). Kullanım: python -I icerik/celdirici_duzelt.py"""
import json, os

KOK = os.path.dirname(os.path.abspath(__file__))

YENI = {
 ("emn", 1): ["Virajlarda devrilme riskinin artmasına", "Fren mesafesinin belirgin kısalmasına", "Lastiklerin yola daha iyi tutunmasına", "Yakıt tüketiminin belirgin azalmasına"],
 ("emn", 3): ["Yola çıktıktan kısa süre sonra kontrol edilip gerekirse sıkılmalıdır", "Bir kez sıkıca bağlandıysa yolculuk boyunca kontrol gerekmez", "Yalnızca varış noktasında boşaltmadan önce kontrol edilmelidir", "Yük kaymasın diye yolculuk boyunca gevşek bırakılmalıdır"],
 ("emn", 5): ["Acil çıkışlar ve cam kırma çekiçlerinin yeri", "Takograf cihazının nasıl çalıştığı", "Aracın yakıt deposunun yeri", "Sürücü koltuğunun ayar düğmeleri"],
 ("emn", 7): ["Araç dengesizleşir, fren ve direksiyon performansı bozulur", "Yük tek tarafta toplandığı için yakıt tüketimi azalır", "Arka lastikler daha az yüklendiği için geç aşınır", "Ağırlık öne kaydığı için fren mesafesi kısalır"],
 ("emn", 10): ["Yük ile kasa tabanı arasındaki sürtünmeyi artırmak", "Yükün ağırlığını dingillere eşit dağıtmak", "Kasa tabanını sıcaklık değişiminden korumak", "Yük bağlama kayışlarının yerine geçmek"],
 ("emn", 12): ["Paletler sıkı yerleştirilmeli, kalan boşluklar doldurulmalıdır", "Havalandırma için paletler arasında geniş boşluk bırakılmalıdır", "Ağır paletler devrilmesin diye en üste konmalıdır", "Sıkı yerleştirilen paletlerin ayrıca bağlanmasına gerek yoktur"],
 ("emn", 14): ["Yükün sallanmasıyla devrilme riski", "Soğutma ünitesinin aşırı yüklenmesi", "Fren hava basıncının düşmesi", "Ön lastiklerin hızla aşınması"],
 ("emn", 15): ["İstenen sıcaklığın yolculuk boyunca korunması ve izlenmesi", "Soğutucunun yakıt için geceleri kapatılması", "Kapının havalandırma için ara sıra açılması", "Yükün yalnızca yükleme sırasında soğutulması"],
 ("emn", 16): ["Kırmızı flama veya bez", "Sarı yanıp sönen lamba", "Beyaz reflektörlü bant", "Yeşil flama veya bez"],
 ("emn", 18): ["Plakayı ve ışıkları kapatacak şekilde", "Ağırlığı dingillere dağıtacak şekilde", "Ağır parçalar altta kalacak şekilde", "Kayışlarla sabitlenmiş şekilde"],
 ("emn", 19): ["Yükleme ve istiflemede bu işaretlere uyulmalıdır", "Bu işaretler yalnızca depodaki istif için geçerlidir", "Yük bağlandıysa bu işaretlere uymak gerekmez", "Bu işaretler yalnızca alıcının sorumluluğundadır"],
 ("emn", 20): ["Kemer bulunan koltuklarda yolcuların kemer takması sağlanmalıdır", "Otobüslerde yalnızca sürücünün kemer takması zorunludur", "Şehirlerarası yolculukta yolcuların kemer takması gerekmez", "Yolcuların kemer takıp takmaması yalnızca kendi sorumluluğudur"],
 ("emn", 22): ["Güvenli biniş için yardım etmeli, varsa rampayı kullanmalıdır", "Yolcunun yalnızca refakatçiyle binmesine izin vermelidir", "Yolcuyu en arka koltuğa oturtmalı ve hızla hareket etmelidir", "Yardım etmeden yolcunun kendi başına binmesini beklemelidir"],
 ("emn", 23): ["Güvenli bir yerde durup 112'yi aramalı ve ilk yardım sağlanmalıdır", "Yolculuğa devam edip ilk molada yolcunun durumuna bakmalıdır", "Yolcuya ağrı kesici verip yolculuğa devam etmelidir", "Yolcuyu en yakın benzin istasyonunda bırakıp devam etmelidir"],
 ("emn", 24): ["Dolu, süresi geçmemiş ve kolay ulaşılır olmalıdır", "Çalınmaması için bagajın en altında saklanmalıdır", "Yalnızca ilk kullanımdan sonra kontrol edilmelidir", "Yalnızca yük taşıyan araçlarda bulunmalıdır"],
 ("emn", 25): ["Panik yaratmadan, en yakın kapı ve acil çıkışlardan hızla", "Yolcular önce eşyalarını alarak, sırayla ön kapıdan", "Yangın söndürülene kadar yolcular yerlerinde bekletilerek", "Yalnızca arka kapıdan, önce yaşlılar çıkarılarak"],
 ("ilk", 4): ["10–20 dakika temiz, ılık-soğuk suyla soğutmak", "Yanık bölgesine hemen buz kalıbı koymak", "Yanık bölgesine yağ ya da krem sürmek", "Su toplamış kabarcıkları temiz iğneyle patlatmak"],
 ("ilk", 8): ["Gelen sürücüleri uyararak ikinci bir kazayı önlemek", "Kaza yerini sigorta eksperi için işaretlemek", "Polise kazanın olduğu şeridi göstermek", "Yaralıların yerini ambulansa bildirmek"],
 ("ilk", 9): ["Aracın kaç yaşında olduğu", "Olay yerinin adresi", "Yaralı sayısı", "Yaralıların durumu"],
 ("ilk", 10): ["Hayati tehlike yoksa hareket ettirilmemelidir", "Rahat nefes alması için hemen oturtulmalıdır", "Kan dolaşımı için ayağa kaldırılıp yürütülmelidir", "Sırtüstü yatırılıp başı geriye bükülmelidir"],
 ("ilk", 12): ["Göğüs kemiğinin alt yarısına", "Göğüs kemiğinin en üst ucuna", "Kalbin bulunduğu sol göğüs kafesine", "Mide boşluğunun hemen üstüne"],
 ("ilk", 16): ["Omuzlarına hafifçe dokunup 'İyi misiniz?' diye seslenerek", "Yüzüne soğuk su serperek tepki verip vermediğine bakarak", "Göz kapağını açıp ışık tutarak göz bebeğine bakarak", "Kollarından tutup oturtarak tepki verip vermediğine bakarak"],
 ("ilk", 18): ["Koma (yan yatış) pozisyonu", "Sırtüstü, baş geriye", "Yarı oturur pozisyon", "Yüzüstü, baş yana"],
 ("ilk", 19): ["Kopmalarda ya da baskıyla durmayan uzuv kanamasında", "Her türlü dış kanamada ilk yöntem olarak", "Burun ve kulak kanamalarında hemen", "Baş ve gövde yaralanmalarında"],
 ("ilk", 22): ["Soluk, soğuk ve nemli cilt ile hızlı-zayıf nabız", "Kızarık ve sıcak cilt ile yavaş-güçlü nabız", "Kuru ve sıcak cilt ile düzenli-yavaş nabız", "Pembe ve kuru cilt ile güçlü-normal nabız"],
 ("ilk", 23): ["Üstü örtülerek ısıtılmalıdır", "Susuzluk için su içirilmelidir", "Kendine gelmesi için yürütülmelidir", "Serinlemesi için üstü açılmalıdır"],
 ("ilk", 27): ["Alkol tepki süresini uzatır, dikkat ve görüşü bozar", "Az miktarda alkol tepki süresini kısaltır ve dikkati artırır", "Sade kahve ve soğuk duş alkolün etkisini hemen giderir", "Alkolün etkisi yalnızca gece sürüşlerinde ortaya çıkar"],
 ("ilk", 28): ["Prospektüs okunmalı, hekim ya da eczacıya sorulmalıdır", "Reçetesiz ilaçlar sürüşü etkilemediğinden bakmaya gerek yoktur", "Etkisini azaltmak için ilaç yarım doz alınmalıdır", "İlaç yalnızca sürüş bittikten sonra hiç sorgusuz alınmalıdır"],
 ("ilk", 29): ["Koltuk doğru ayarlanmalı, molalarda esneme hareketleri yapılmalıdır", "Koltuk geriye yatırılmalı, molalar kısa tutulmalıdır", "Direksiyona uzak oturulmalı, mola sayısı azaltılmalıdır", "Bel desteği kullanılmamalı, molalar araçta geçirilmelidir"],
 ("ilk", 30): ["Gece geç saatlerden sabaha kadar ve öğleden sonra erken saatler", "Sabah 10–12 arası ve akşam yemeğinden önceki saatler", "Akşam 18–20 arası ve gece yarısından hemen önceki saatler", "Öğle yemeğinden önce ve sabah kahvaltıdan hemen sonra"],
 ("ilk", 31): ["Yeterli zaman ayırıp sakin ve planlı sürmek", "Zaman kazanmak için sık şerit değiştirmek", "Gecikmeyi telafi etmek için hızı artırmak", "Hata yapan sürücüleri korna ile uyarmak"],
 ("mev", 3): ["Ayrıca tehlikeli madde (ADR / SRC 5) eğitimi ve belgesi gerekir", "SRC 4 belgesi olan sürücü ek belge olmadan taşıyabilir", "SRC 3 belgesi olan sürücü ek belge olmadan taşıyabilir", "Aracın uygun olması yeterlidir, sürücüye ek belge gerekmez"],
 ("mev", 4): ["Ehliyet aracı kullanma izni, SRC ticari taşımacılık yeterliliğidir", "SRC belgesi, ticari araçlarda ehliyetin yerine geçer", "Ehliyet ticari, SRC ise hususi araç kullanımı içindir", "İkisi aynı yeterliliği gösterir, biri yeterlidir"],
 ("mev", 7): ["Yükün evrakta yazanla uyumlu olduğunu kontrol etmelidir", "Evrakı yalnızca sınır kapısında göndericiden istemelidir", "Evrakı göndericide bırakıp yalnızca yükü almalıdır", "Evrak kontrolünü varışta alıcıya bırakmalıdır"],
 ("mev", 13): ["Ticari taşımacılık yapan sürücünün mesleki yeterliliğini belgelemek", "Ticari aracın teknik muayeneden geçtiğini belgelemek", "Sürücünün sağlık raporu olduğunu belgelemek", "Taşımacı firmanın yetki belgesi olduğunu belgelemek"],
 ("mev", 17): ["Araçta kimlerin bulunduğunu göstermek; kaza ve denetimde kullanmak", "Yolcuların ödediği bilet ücretlerini kayıt altına almak", "Yolcuların koltuk ve bagaj tercihlerini kaydetmek", "Sürücünün çalışma ve dinlenme sürelerini kaydetmek"],
 ("mev", 18): ["Koltuk ferdi kaza sigortası", "Kasko sigortası", "Hayat sigortası", "Sağlık sigortası"],
 ("mev", 19): ["Zorunlu trafik (mali sorumluluk) sigortası", "Kasko sigortası", "Koltuk ferdi kaza sigortası", "Sağlık sigortası"],
 ("mev", 24): ["Gazı yavaşça bırakıp direksiyonu düz tutmalı", "Frene sert basıp aracı hemen durdurmalı", "Direksiyonu çevirip yol kenarına yönelmeli", "Vites küçültüp gaza basarak çekiş sağlamalı"],
 ("mev", 31): ["Sakin kalıp dinlemek, çözülemiyorsa yetkiliye iletmek", "Kuralları hatırlatıp yolcuyu ilk durakta indirmek", "Yolculuk bitene kadar yolcuyla hiç konuşmamak", "Diğer yolcuların önünde yolcuyu uyarmak"],
 ("mev", 33): ["Karşılık vermeden güvenli sürüşe devam etmek", "Selektörle uyararak hatasını göstermek", "Yanına yaklaşıp sözlü olarak uyarmak", "Önüne geçip yavaşlayarak ders vermek"],
 ("mev", 35): ["Temiz, düzgün giyimli ve saygılı olmak", "Teslimatları hızlandırmak için kuralları esnetmek", "Müşteriye firmanın sorunlarını anlatmak", "Teslim saatini kendi programına göre değiştirmek"],
 ("sur", 2): ["Önce en az 15 dakika, sonra en az 30 dakika", "Önce en az 30 dakika, sonra en az 15 dakika", "Üç kez en az 15 dakika", "Önce en az 10 dakika, sonra en az 35 dakika"],
 ("sur", 8): ["Aracın hızını ve sürücünün sürüş-dinlenme sürelerini kaydetmek", "Aracın yakıt tüketimini ve motor arızalarını kaydetmek", "Aracın konumunu firmaya anlık olarak göndermek", "Fren ve lastik basıncını sürekli denetlemek"],
 ("sur", 14): ["Mola sayılmaz, diğer iş olarak kaydedilir", "Araç durduğu için mola olarak kaydedilir", "Dinlenme süresine eklenerek kaydedilir", "Hazır bulunma olarak mola yerine geçer"],
 ("sur", 17): ["Önce en az 3 saat, sonra en az 9 saat", "Önce en az 9 saat, sonra en az 2 saat", "İki kez en az 5 saat", "Önce en az 1 saat, sonra en az 10 saat"],
 ("sur", 19): ["Belirli süre içinde ek dinlenmeyle telafi edilir", "Eksik süre bir sonraki günlük dinlenmeden düşülür", "Eksik süre fazla mesai ücreti olarak ödenir", "Eksik süre telafi edilmez, kayıtlara işlenir"],
 ("sur", 20): ["6 adet 24 saatlik dönem sonunda", "10 adet 24 saatlik dönem sonunda", "14 adet 24 saatlik dönem sonunda", "Sürücünün kendi belirlediği gün"],
 ("sur", 22): ["Takograf diskine (kayıt kâğıdına)", "Sürücünün takograf kartına", "Cihazın dahili hafızasına", "Aracın seyir defterine"],
 ("sur", 24): ["Yetkili makama bildirilir ve yeni kart istenir", "Yeni kart gelene kadar firma kartı kullanılır", "Yeni kart gelene kadar takograf kapatılır", "Aynı firmadaki sürücünün kartı kullanılır"],
 ("sur", 25): ["Sürücünün yol boyunca harcadığı paraları", "Aracın hızını", "Sürüş süresini", "Dinlenme süresini"],
 ("sur", 32): ["İşletme (şirket) kartı", "Denetim kartı", "Atölye kartı", "Sürücü kartı"],
 ("sur", 35): ["Sürelerini elle kaydeder, cihazı en kısa sürede onartır", "Kayıt tutmadan seferi tamamlar, dönüşte bildirir", "Sürelerini cep telefonuna not edip cihazı onartmaz", "Takograf onarılana kadar aracı hiç kullanmaz"],
 ("tek", 0): ["Sert frende tekerleklerin kilitlenmesini önleyerek direksiyon hâkimiyetini korur", "Her zeminde fren mesafesini kesin olarak yarıya indirir", "Yokuş inişlerinde servis frenine gerek bırakmaz", "Tekerlekleri kilitleyerek aracın en kısa mesafede durmasını sağlar"],
 ("tek", 1): ["Frenler ısınır ve etkisini kaybeder (fading)", "Fren balataları soğuyarak sertleşir", "Hava tankları aşırı basınçla dolar", "ABS sistemi kalıcı olarak devre dışı kalır"],
 ("tek", 3): ["Kışın donarak fren sisteminin arızalanması", "Hava basıncının olması gerekenden yükselmesi", "Fren balatalarının daha hızlı aşınması", "Hava kompresörünün yağ yakması"],
 ("tek", 4): ["Devir saatinin yeşil bölgesinde", "Devir saatinin kırmızı bölgesinde", "Her viteste en düşük devirde", "Her viteste en yüksek devirde"],
 ("tek", 5): ["Yakıt tüketiminin ve lastik aşınmasının artmasına", "Yol tutuşunun artmasına ve fren mesafesinin kısalmasına", "Yakıt tüketiminin azalmasına ve konforun artmasına", "Lastiğin daha geç ısınmasına ve ömrünün uzamasına"],
 ("tek", 9): ["Gösterge panelinde uyarı ışığı ve sesli ikaz", "Takograf ekranındaki hata kaydı", "Motor devrinin kendiliğinden yükselmesi", "Fren pedalının sertleşmesi dışında hiçbir şey"],
 ("tek", 10): ["Motor freni devre dışı kalır, frenler aşırı ısınır", "Motor freni güçlenir, frenlere gerek kalmaz", "Yakıt tüketimi artar ama fren etkilenmez", "Vites kutusu korunur, frenler daha iyi çalışır"],
 ("tek", 11): ["Frene güçlü ve sürekli basıp direksiyonla yön vermelidir", "Frene aralıklı (pompalayarak) basıp direksiyonu düz tutmalıdır", "Önce el frenini çekip sonra frene basmalıdır", "Frene hafifçe basıp aracın kendi durmasını beklemelidir"],
 ("tek", 12): ["Servis frenini kullanmadan aracı yavaşlatıp frenlerin ısınmasını önler", "Tekerleklerin kilitlenmesini önleyerek direksiyon hâkimiyeti sağlar", "Aracın savrulmasını önlemek için tekerleklere ayrı ayrı fren uygular", "Park hâlindeki aracın kaymasını önlemek için tekerlekleri kilitler"],
 ("tek", 13): ["Hız sabitleyici (cruise control)", "Retarder (yavaşlatıcı)", "Şerit takip sistemi", "Motor freni"],
 ("tek", 14): ["Hava direncini azaltarak yakıt tüketimini düşürmek", "Kabine giren havayı artırarak motoru soğutmak", "Aracın yol tutuşunu artırarak fren mesafesini kısaltmak", "Yan rüzgârın etkisini tamamen ortadan kaldırmak"],
 ("tek", 15): ["Trafiği önceden okuyarak ani fren ve hızlanmalardan kaçınmak", "Önündeki araca yakın gidip rüzgâr direncinden yararlanmak", "Varış saatine göre hızı sürekli ayarlamak", "Boş yolda yakıt tasarrufu için vitesi boşa almak"],
 ("tek", 17): ["Sağ yanındaki kör noktada kalan bisiklet ve yayalara", "Sol şeritten kendisini geçmeye çalışan araçlara", "Karşı yönden gelen ağır taşıtlara", "Arkasından gelen araçların takip mesafesine"],
 ("tek", 24): ["Turbonun rölantide soğumasını sağlamak", "Akünün tam olarak şarj olmasını sağlamak", "Yakıt filtresindeki havayı atmak", "Fren hava tanklarını doldurmak"],
 ("tek", 27): ["Beşinci teker (semer)", "Diferansiyel", "Kardan mili", "Çeki demiri"],
 ("tek", 29): ["Dorse ayakları tamamen kaldırılmalı ve kilit kontrol edilmelidir", "Dorse ayakları yere değecek kadar indirilmiş bırakılmalıdır", "Kilit ilk kilometrelerde kendiliğinden oturacağından kontrol gerekmez", "Hava hortumları yalnızca yokuş inişlerinde takılmalıdır"],
 ("tek", 30): ["Savrulma ve devrilme riskini azaltmak için tekerleklere ayrı ayrı fren uygular", "Frende tekerleklerin kilitlenmesini önleyip fren mesafesini her zaman kısaltır", "Yokuş inişlerinde servis frenini kullanmadan aracı yavaşlatır", "Motor gücünü artırarak kaygan zeminde çekişi iyileştirir"],
 ("tek", 32): ["Kaygan zeminde hızı erken düşürüp ani frenden kaçınmak", "Kaygan zeminde yalnızca dorse frenini kullanmak", "Virajda frene basarak hızı düşürmek", "Dorseyi tek tarafa yükleyerek dengeyi artırmak"],
 ("tek", 33): ["Yardımcıdır ama aşırı hızın sonuçlarını ortadan kaldırmaz", "Her hızda devrilmeyi ve savrulmayı kesin olarak önler", "Bu sistemler varken takip mesafesi kısaltılabilir", "Kaygan zeminde fren mesafesini kuru zemindeki kadar kısaltır"],
 ("ulu", 2): ["Uluslararası motorlu taşıt sigorta belgesi", "Tehlikeli madde taşıma izin belgesi", "Gümrük transit izin belgesi", "Uluslararası sürücü belgesi"],
 ("ulu", 6): ["İçeriğini bilmediği paketi araca almamak", "Paketi teslim alıp gümrükte beyan etmek", "Gönderenin kimliğini alıp paketi taşımak", "Paketi yükün arasına koyup mühürlemek"],
 ("ulu", 7): ["Kendini tehlikeye atmadan yetkililere bildirmek", "Kişileri ilk park yerinde kendisi indirmek", "Firmaya bildirip sınıra kadar devam etmek", "Kişilerin yardım istemesini beklemek"],
 ("ulu", 11): ["IRU (Uluslararası Karayolu Taşımacılığı Birliği)", "Dünya Gümrük Örgütü (WCO)", "Uluslararası Ticaret Odası (ICC)", "Avrupa Ekonomik Komisyonu (UNECE)"],
 ("ulu", 13): ["Transit ülkelerde yükün sınırda açılmadan geçebilmesi", "Sürücünün transit ülkelerde vizesiz geçebilmesi", "Aracın transit ülkelerde yol ücreti ödememesi", "Yükün transit ülkelerde vergiden muaf satılabilmesi"],
 ("ulu", 16): ["Araç ekiplerinin çalışma ve dinlenme sürelerini", "Tehlikeli maddelerin karayoluyla taşınmasını", "Uluslararası eşya taşıma sözleşmesini", "Gümrük transit işlemlerini"],
 ("ulu", 17): ["Yabancı bir ülkenin kendi içindeki iki nokta arasında taşıma yapmak", "Bir ülkeden geçerek üçüncü bir ülkeye yük götürmek", "Kendi ülkesinden yabancı bir ülkeye yük götürmek", "Yabancı ülkeden kendi ülkesine dönüş yükü almak"],
 ("ulu", 18): ["Yasaktır ya da özel izne bağlıdır", "AB ülkelerinde izinsiz serbesttir", "Yalnızca boş dönüşlerde serbesttir", "CMR belgesiyle serbestçe yapılır"],
 ("ulu", 19): ["CEMT (ECMT) belgesi", "İkili geçiş belgesi", "TIR karnesi", "ATA karnesi"],
 ("ulu", 20): ["İkili geçiş belgesi", "CEMT belgesi", "TIR karnesi", "A.TR belgesi"],
 ("ulu", 21): ["A.TR dolaşım belgesi", "EUR.1 belgesi", "ATA karnesi", "TIR karnesi"],
 ("ulu", 23): ["Pasaport (ve gerekiyorsa vize)", "Yalnızca nüfus cüzdanı", "SRC belgesinin noter onaylı sureti", "Uluslararası öğrenim belgesi"],
 ("ulu", 24): ["Gümrük mühürlerinin ve araç kapılarının sağlam olduğu", "Takograf kartının süresinin bir yıldan uzun olduğu", "Yakıt deposunun tamamen dolu olduğu", "Araçtaki yolcu sayısının belgeyle uyduğu"],
 ("ulu", 25): ["Araç kilitlenmeli, güvenli ve aydınlık park yeri seçilmelidir", "Kontrol kolaylığı için branda ve kapılar açık bırakılmalıdır", "Uzun molalar ıssız ve karanlık yerlerde verilmelidir", "Araç çalışır durumda bırakılıp kabinde dinlenilmelidir"],
 ("ulu", 26): ["İşbirliği yapmalı ve istenen belgeleri sunmalıdır", "Yükü yalnızca firma temsilcisi gelince göstermelidir", "Mühürlü yük için kontrol hakkı olmadığını söylemelidir", "Belgeleri verip yükü göstermeyi reddetmelidir"],
 ("ulu", 27): ["Yerel yetkililere ve firmaya bildirip Yeşil Kart bilgilerini paylaşmak", "Ülkeye dönünce Türkiye'deki sigorta şirketine bildirmek", "Karşı tarafla anlaşıp yetkililere haber vermemek", "Yalnızca firmaya haber verip yoluna devam etmek"],
}


def main():
    degisen = 0
    for (ad, n), yeni in YENI.items():
        yol = os.path.join(KOK, "sorular", ad + ".json")
        veri = json.load(open(yol, encoding="utf-8"))
        assert len(yeni) == 4 and len(set(yeni)) == 4, (ad, n)
        veri[n]["c"] = yeni
        json.dump(veri, open(yol, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
        degisen += 1
    print(degisen, "soru güncellendi")


if __name__ == "__main__":
    main()
