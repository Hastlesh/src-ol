# -*- coding: utf-8 -*-
"""Çeldirici düzeltmesi (2. tur): doğru cevabı belirgin en uzun olan sorularda yalnızca YANLIŞ şıkları değiştirir.
Biçim: {dosya: {sıra: [yanlış1, yanlış2, yanlış3]}} — doğru şık (ilk şık) aynı kalır.
Kullanım: python -I icerik/celdirici_2.py"""
import json, os, sys

KOK = os.path.dirname(os.path.abspath(__file__))
YAMALAR = {}


def yama(dosya, veri):
    YAMALAR.setdefault(dosya, {}).update(veri)


yama("emn_2", {
 3: ["Kalan yük azaldığı için bağlamaları gevşetip devam etmek", "Boşalan alanı doldurmadan hızını normale çıkarmak", "Yük hafiflediği için lastik basıncını düşürmek"],
 5: ["Ağırlık merkezi alçaldığı için araç daha dengeli olur", "Yük tarafındaki lastikler daha iyi tutunur ve fren kısalır", "Araç yalnızca boşken dengesizleşir, yüklüyken etkilenmez"],
 10: ["Yuvarlanma yönüne boş alan bırakılıp serbest konmalıdır", "Üst üste dizilip yalnızca branda ile örtülmelidir", "Kapı tarafına dizilip kapı kapağıyla tutulmalıdır"],
 13: ["Yükü kasa tabanından yükselterek havalandırmak", "Yükün ağırlığını kasa duvarlarına aktarmak", "Bağlama kayışlarının sayısını azaltmayı sağlamak"],
 14: ["Varışa kadar devam edip boşaltmada kontrol etmeli", "Virajlarda hızlanarak yükü yerine oturtmaya çalışmalı", "Sert fren yaparak yükü öne dayatıp devam etmeli"],
 15: ["Bağlanmamış yükün yakıt tüketimini belirgin artırması", "Bağlanmamış yükün takograf kayıtlarını bozması", "Bağlanmamış yükün lastikleri hızla soğutması"],
 16: ["Branda sıkı gerilirse yükü kayışlar kadar iyi tutar", "Branda aracın ağırlığını artırarak dengeyi bozar", "Branda yükü yağmurdan koruyamadığı için yetersizdir"],
 17: ["Forkliftin önünde durup operatörü el işaretiyle yönlendirmeli", "Yüklemeyi hızlandırmak için askıdaki yükün altında çalışmalı", "Kısa süreli işlerde kask ve eldivene gerek olmadığını bilmeli"],
 19: ["Virajda frene basarak hızı virajın ortasında düşürmek", "Virajı kesip daha kısa yoldan dönerek çalkantıyı azaltmak", "Virajda hafifçe hızlanarak sıvıyı geriye itmek"],
 21: ["Yükün sıkışarak daha iyi korunması ve kaymaması", "Aracın yere daha iyi basarak fren mesafesinin kısalması", "Daha az sefer yapılarak yakıt tasarrufu sağlanması"],
 23: ["Yükün daha hızlı donarak ağırlaşmasını sağlamak için", "Soğutucunun daha az çalışıp yakıt tasarrufu yapması için", "Kapı açıldığında soğuk havanın kaçmasını önlemek için"],
 24: ["Beyaz ışık veya beyaz reflektörle", "Sarı yanıp sönen ışık veya sarı bantla", "Gece taşan yük işaretlenmez, gündüz işaretlenir"],
 26: ["Trafiğin az olduğu ıssız ve karanlık bir yol kenarı", "Otoyolun emniyet şeridinde dörtlüler yakılarak", "Şehir dışında kimsenin görmediği orman yolu"],
 30: ["Hemen durup araçtan inerek ne istediklerini sormak", "Yavaşlayıp camı açarak kim olduklarını öğrenmek", "Durup yükün belgelerini göstererek şüpheyi gidermek"],
 31: ["Yalnızca kabin içi ve kişisel eşyalar", "Yalnızca lastik basınçları ve yakıt seviyesi", "Yalnızca takograf ekranındaki süre bilgisi"],
 32: ["Teslim belgesinin hızlı imzalanmasını sağlamak için", "Alıcının yük bedelini ödeyip ödemediğini anlamak için", "Teslimatın kaç dakika sürdüğünü kayda geçirmek için"],
 33: ["Yakıt tüketimini azaltır ama teslim süresini uzatır", "Kısa yollar kullanıldığı için güvenliği artırır", "Firmaya bilgi vermek yalnızca kaza olursa gerekir"],
 34: ["Yolcunun istediği her noktada, yol kenarında", "Trafik ışığında beklerken şerit üzerinde", "Otoyol emniyet şeridinde dörtlüler yakılarak"],
 35: ["Yolcuların biletlerini kontrol ettiğinden ve uyuduklarından", "Bagaj kapaklarının havalandırma için açık olduğundan", "Ayaktaki yolcuların tutamaklara tutunduğundan"],
 36: ["Yolcuların koltuklara daha sıkı oturup güvende olmasına", "Yolcuların yolculuk süresinin kısalmasına", "Yalnızca sürücünün yorulmasına, yolcuları etkilemez"],
 38: ["Bagaj bölmesinin kilidini açmak için", "Koltuk ve rafların ayarını yapmak için", "Sürücü kabinine izinsiz girişi önlemek için"],
 39: ["Aracı kullanmaya devam ederken yolcuyla tartışarak susturmak", "Diğer yolcuların yolcuyu araçtan çıkarmasını istemek", "Hızlanıp sert fren yaparak yolcuyu uyarmak"],
 40: ["Güzergâh, varış saati ve mola yerlerinin listesi", "Sürücünün kendini tanıtması ve firma bilgileri", "Bilet iade koşulları ve bagaj ücretleri"],
 43: ["Bagajın ağırlığına göre ek ücret hesaplanması", "Bagajların araç içinde doğru rafa konması", "Yolcunun bilet numarasının saklanması"],
 44: ["Yolcunun koltuğunun altına sıkıca yerleştirilmelidir", "Bagaj bölümünün en arkasına konup üstü örtülmelidir", "Yolcunun kucağında, kapağı kapalı olarak taşınmalıdır"],
 46: ["Yolcunun bulunduğu yerde, şerit üzerinde hemen durmak", "İsteği ilk planlı molaya kadar hiç dikkate almamak", "Yolcuyu en yakın yerleşim yerinde indirip devam etmek"],
 47: ["Sefer sürelerini uzattığı için firmaya zarar verir", "Yalnızca yolcuları ilgilendirir, firmaya etkisi yoktur", "Bilet fiyatlarının düşmesine yol açar"],
 48: ["Koridorda tekerlekleri kilitlenmeden bırakılarak", "Acil çıkış kapısının önüne yaslanarak", "Yolcunun kucağına katlanmış olarak verilerek"],
 49: ["Yolcuların bilet ücretlerinin hesaplanması", "Sürücünün çalışma sürelerinin kayda geçmesi", "Aracın yakıt tüketiminin hesaplanması"],
 50: ["Seferi uzatarak varış saatini esnetmek", "Yolcuların ek harcama yapmasını sağlamak", "Yalnızca aracın yakıt alması için zaman kazanmak"],
 54: ["Taşınan maddenin miktarını (ton veya litre)", "Taşınan maddenin üretildiği ülkeyi", "Aracın taşıyabileceği en yüksek ağırlığı"],
 55: ["Rüzgârı karşıdan alarak, dumanın içinden geçerek", "Sızıntıya en yakın noktadan, en kısa yoldan", "Rüzgâr yönüne bakılmaksızın hızla, koşarak"],
 56: ["Aracın plakası ve rengi", "Sürücünün adı ve yaşı", "Aracın markası ve modeli"],
 57: ["Evet, SRC 4 tehlikeli maddeyi de kapsar", "Evet, yalnızca kısa mesafeli taşımalarda", "Evet, firma yazılı izin verirse"],
})

yama("emn_3", {
 0: ["Hafif ve hacimli kolilerde, kayış yetersiz kalınca", "Kırılabilir cam eşyada, kayıştan daha nazik olduğu için", "Tekstil ürünlerinde, yükü ezmediği için"],
 1: ["Park freni çekilmesi yeterlidir, ayrıca bağlamaya gerek yoktur", "Makine kendi ağırlığıyla durur, bağlanmadan taşınabilir", "Kepçe havada bırakılıp makine tek kayışla bağlanmalıdır"],
 3: ["Yan kapaklar yalnızca yağmuru engeller, yükle ilgisi yoktur", "Yan kapaklar yükü tutar ama aracı ağırlaştırdığı için sakıncalıdır", "Yan kapaklar yeterlidir, yalnızca arka kapak güçlendirilmelidir"],
 4: ["Motor çalışır, araç viteste bırakılır", "Araç boş vitese alınıp el freni indirilir", "Kapılar açık bırakılıp araç rampaya yaslanır"],
 5: ["Kasa tabanının rengi yükleme sırasını belirlediği için", "Taban sağlamsa yakıt tüketimi düştüğü için", "Taban kontrolü takograf kaydı için zorunlu olduğu için"],
 7: ["Yeni alınmış ve hiç kullanılmamış olduğunda", "Hava kuru ve sıcak olduğunda", "Yük çok hafif olduğunda"],
 8: ["Kapı açılınca yükün havalanıp soğumasına yol açtığı için", "Arka dingili hafiflettiği için fren mesafesini kısalttığı için", "Kapı yükün ağırlığıyla daha sıkı kapandığı için"],
 9: ["Kapının tam önünde durup kapıyı hızla açmalıdır", "Kapıyı açtıktan sonra yükün kaymasını içeriden kontrol etmelidir", "Yükün düşmemesi için kapıyı araç hareketliyken aralamalıdır"],
 10: ["Aracı geriye çekerek durma mesafesini kısaltır", "Aracın ön tekerleklerini kaldırarak fren yaptırır", "Sıvı tankta sabit kaldığı için hiçbir etki yapmaz"],
 11: ["Tankerin taşıma kapasitesini artırmak", "Sıvının sıcaklığını sabit tutmak", "Tankerin daha hızlı boşaltılmasını sağlamak"],
 12: ["Uzun yükün virajda kendiliğinden ortalanacağına", "Virajın daha geniş alındığında yükün kayacağına", "Uzun yük olduğu için virajda hızlanılması gerektiğine"],
 13: ["Kapıları açarak yükü doğal yolla serinletmelidir", "Arızayı teslimde alıcıya söylemek yeterlidir", "Yükü en yakın uygun yerde boşaltıp dönmelidir"],
 14: ["Kasanın hafiflemesine ve yakıt tasarrufuna yol açar", "Yük tek noktada olduğu için daha kolay bağlanır", "Ağırlık tek noktada olduğu için dingillere eşit dağılır"],
 15: ["Hayvanların hareket etmesini engellemek için", "Aracın yakıt tüketimini azaltmak için", "Yalnızca kötü kokuyu dışarı atmak için"],
 16: ["Varış süresini kısaltacak şekilde hızlı ve sert", "Sık şerit değiştirerek trafiği aşan", "Virajlara hızlı girip düzlükte yavaşlayan"],
 17: ["Taşıma kapasitesi yalnızca araç vergisini belirlediği için", "Kapasite aşılırsa takograf kayıt yapmadığı için", "Kapasite yalnızca aracın rengine ve modeline göre belirlendiği için"],
 18: ["Ağırlık arkada toplandığı için araç daha dengeli olur", "Arka dingil daha çok yük aldığı için fren mesafesi kısalır", "Ön tekerlekler hafiflediği için yakıt tüketimi azalır"],
 20: ["Yükün rengi ve ambalaj türü", "Alıcının adı ve teslim saati", "Yolun uzunluğu ve geçiş ücretleri"],
 21: ["Yakıt tasarrufu sağlanır, başka bir sonucu yoktur", "Takograf kaydında teslim saati görünmez", "Alıcının yükü geç fark etmesine yol açar"],
 22: ["Yakıt tüketiminin doğru hesaplanabilmesi için", "Hız sınırlarının araca otomatik yüklenmesi için", "Sürücünün çalışma süresinin uzatılabilmesi için"],
 25: ["Yük sahibi oldukları için yeni adrese hemen gitmek", "Yükü onlara teslim edip imza almak", "Firmaya sonra haber vermek üzere yeni adrese gitmek"],
 26: ["Kemer takmayan yolcuları ilk durakta indirmek", "Kemer takmak isteğe bağlı olduğu için bir şey yapmamak", "Yolcuların kemer takıp takmadığını varışta kontrol etmek"],
 28: ["Yakıt tüketiminin ve fren aşınmasının artması", "Aracın ağırlık merkezinin alçalması", "Koridordaki yolcuların sürücüyü rahatsız etmesi"],
 30: ["Kapıları hızlı kapatarak sıcak havanın kaçmasını önlemek", "Yolcuları sefer saatine yetişmek için acele ettirmek", "Basamaklara su dökerek buzu eritmek"],
 31: ["Seyir hâlinde havalandırma için sürekli açık tutulur", "Bagaj ve büyük eşyaları araca yüklemek için kullanılır", "Yalnızca araç bakımdayken teknik ekip kullanır"],
 32: ["Kapıyı araç hareket hâlindeyken kilitli tutar", "Kapının açılma hızını ayarlar", "Kapı açıkken klimayı otomatik kapatır"],
 33: ["Çocukların koridorda oynamasına izin verip ebeveynleri uyarmamak", "Çocukları güvenlik için sürücünün yanına oturtmak", "Çocukların güvenliğinin yalnızca ebeveynin işi olduğunu söylemek"],
 34: ["Kavgaya müdahale etmek için aracı kullanırken arkaya dönmek", "Hızlanıp sert frenle yolcuları yerlerine oturtmak", "Hiçbir şey yapmadan varış noktasına kadar devam etmek"],
 36: ["Hiçbir açıklama yapmadan varış saatini beklemelerini istemek", "Gecikmenin yolculardan kaynaklandığını söylemek", "Gecikmeyi hızı artırarak telafi edeceğini söylemek"],
 37: ["Yolcu memnuniyetini etkilemez, yalnızca görünüm meselesidir", "Temizlik ve havalandırma yakıt tüketimini belirgin artırır", "Yalnızca sürücüyü ilgilendirir, yolcuları etkilemez"],
 38: ["Yolcuyla tartışıp hasarın onun hatası olduğunu söylemeli", "Hasarlı bagajı atıp yolcuya yeni bagaj almasını söylemeli", "Hasarın taşımacılıkta normal olduğunu söyleyip geçmeli"],
 39: ["Yolcuların uyumaması için çok soğuk bir sıcaklıkta", "Kış aylarında en yüksek ısıtma kademesinde", "Yakıt tasarrufu için hiç kullanılmadan"],
 40: ["En arka koltuklara yerleştirip ayrıca ilgilenmeyerek", "Kalabalık seferlerde ayakta yolculuk etmelerini isteyerek", "Kendi yerlerini kendilerinin bulmasını bekleyerek"],
 41: ["Ek yolcu koltuğu ve geniş bagaj bölmesi", "Araç dışına takılan süs ve reklam panoları", "Ek yakıt deposu ve yedek akü"],
 43: ["Aracın boş olduğunu ve yük taşımadığını kesin gösterir", "Aracın turistik amaçlı kullanıldığını gösterir", "Aracın uluslararası sefer yaptığını gösterir"],
 44: ["Küçük miktarlarda her zaman serbesttir, belge gerekmez", "Gece saatlerinde ve kısa mesafede serbesttir", "Firma yazılı talimat verirse sürücü sorumlu olmaz"],
})


def main():
    toplam = 0
    for dosya, degisim in YAMALAR.items():
        yol = os.path.join(KOK, "sorular", dosya + ".json")
        veri = json.load(open(yol, encoding="utf-8"))
        for n, yanlislar in degisim.items():
            assert len(yanlislar) == 3, (dosya, n)
            yeni = [veri[n]["c"][0]] + yanlislar
            assert len(set(yeni)) == 4, (dosya, n)
            veri[n]["c"] = yeni
            toplam += 1
        json.dump(veri, open(yol, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
    print(toplam, "soru güncellendi")


if __name__ == "__main__":
    main()
