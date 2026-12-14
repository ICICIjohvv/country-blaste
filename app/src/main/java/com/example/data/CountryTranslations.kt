package com.example.data

data class CountryText(val name: String, val capital: String, val fact: String)

object CountryTranslations {
    private val hiRaw = """
भारत|नई दिल्ली|भारत दुनिया का सबसे ज़्यादा आबादी वाला देश है।
जापान|टोक्यो|जापान 6,800 से ज़्यादा द्वीपों से मिलकर बना है।
फ़्रांस|पेरिस|फ़्रांस दुनिया में सबसे ज़्यादा घूमे जाने वाला देश है।
जर्मनी|बर्लिन|जर्मनी की सीमाएँ नौ देशों से लगती हैं।
इटली|रोम|दुनिया का सबसे छोटा देश वेटिकन सिटी रोम के अंदर है।
ब्राज़ील|ब्रासीलिया|अमेज़न के ज़्यादातर जंगल ब्राज़ील में हैं।
कनाडा|ओटावा|कनाडा की तटरेखा किसी भी देश से सबसे लंबी है।
अमेरिका|वॉशिंगटन डी.सी.|अमेरिका में 50 राज्य हैं।
ब्रिटेन|लंदन|बिग बेन घंटे का नाम है, घड़ी वाली मीनार का नहीं।
ऑस्ट्रेलिया|कैनबरा|सिडनी नहीं, कैनबरा ऑस्ट्रेलिया की राजधानी है।
चीन|बीजिंग|चीन में कई सदियों में बनी महान दीवार है।
रूस|मॉस्को|रूस में ग्यारह टाइम ज़ोन हैं।
मेक्सिको|मेक्सिको सिटी|मेक्सिको सिटी एक प्राचीन झील के ऊपर बसा है।
स्पेन|मैड्रिड|स्पेन में हर साल ला टोमैटीना टमाटर फेंकने का उत्सव होता है।
अर्जेंटीना|ब्यूनस आयर्स|टैंगो नृत्य की शुरुआत ब्यूनस आयर्स इलाक़े में हुई।
नाइजीरिया|अबुजा|नाइजीरिया अफ़्रीका का सबसे ज़्यादा आबादी वाला देश है।
मिस्र|काहिरा|गीज़ा का महान पिरामिड मिस्र में है।
तुर्की|अंकारा|इस्तांबुल दो महाद्वीपों में फैला है, पर राजधानी अंकारा है।
सऊदी अरब|रियाद|सऊदी अरब में कोई स्थायी नदी नहीं है।
दक्षिण कोरिया|सियोल|दक्षिण कोरिया के-पॉप और किमची के लिए मशहूर है।
थाईलैंड|बैंकॉक|बैंकॉक का पूरा नाम दुनिया के सबसे लंबे शहर-नामों में से एक है।
पाकिस्तान|इस्लामाबाद|दुनिया की दूसरी सबसे ऊँची चोटी K2 पाकिस्तान की सीमा पर है।
बांग्लादेश|ढाका|कॉक्स बाज़ार दुनिया के सबसे लंबे प्राकृतिक समुद्र तटों में से एक है।
स्वीडन|स्टॉकहोम|नोबेल पुरस्कार हर साल स्टॉकहोम में दिए जाते हैं।
नॉर्वे|ओस्लो|नॉर्वे अपनी गहरी फ़्योर्ड घाटियों के लिए मशहूर है।
फ़िनलैंड|हेलसिंकी|फ़िनलैंड में लगभग 1,88,000 झीलें हैं।
डेनमार्क|कोपेनहेगन|डेनमार्क का झंडा सबसे पुराने इस्तेमाल में रहे झंडों में से है।
स्विट्ज़रलैंड|बर्न|स्विट्ज़रलैंड की चार राष्ट्रीय भाषाएँ हैं।
नीदरलैंड|एम्स्टर्डम|नीदरलैंड का बड़ा हिस्सा समुद्र तल से नीचे है।
बेल्जियम|ब्रसेल्स|बेल्जियम चॉकलेट, वैफ़ल और फ़्राइज़ के लिए मशहूर है।
पोलैंड|वारसॉ|मैरी क्यूरी का जन्म वारसॉ में हुआ था।
यूनान|एथेंस|पहले आधुनिक ओलंपिक खेल 1896 में एथेंस में हुए थे।
पुर्तगाल|लिस्बन|लिस्बन यूरोप की सबसे पुरानी राजधानियों में से एक है।
आयरलैंड|डबलिन|आयरलैंड को एमरल्ड आइल यानी पन्ना द्वीप कहते हैं।
ऑस्ट्रिया|वियना|वियना को संगीत का शहर कहा जाता है।
यूक्रेन|कीव|यूक्रेन क्षेत्रफल में यूरोप का दूसरा सबसे बड़ा देश है।
कोलंबिया|बोगोटा|कोलंबिया दुनिया के बड़े कॉफ़ी उत्पादकों में से है।
पेरू|लीमा|इंका का प्राचीन शहर माचू पिच्चू पेरू में है।
चिली|सैंटियागो|चिली धरती के सबसे लंबे और पतले देशों में से एक है।
क्यूबा|हवाना|क्यूबा कैरिबियन का सबसे बड़ा द्वीप है।
केन्या|नैरोबी|हर साल वाइल्डबीस्ट के विशाल झुंड केन्या के मासाई मारा में आते हैं।
इथियोपिया|अदीस अबाबा|इथियोपिया को कॉफ़ी की जन्मभूमि माना जाता है।
मोरक्को|रबात|मोरक्को के फ़ेज़ में दुनिया के सबसे पुराने विश्वविद्यालयों में से एक है।
न्यूज़ीलैंड|वेलिंगटन|न्यूज़ीलैंड में लंबे समय से लोगों से ज़्यादा भेड़ें रही हैं।
वियतनाम|हनोई|वियतनाम दुनिया के बड़े कॉफ़ी निर्यातकों में से है।
फ़िलीपींस|मनीला|फ़िलीपींस 7,000 से ज़्यादा द्वीपों से बना है।
यूएई|अबू धाबी|दुबई की बुर्ज ख़लीफ़ा दुनिया की सबसे ऊँची इमारत है।
जमैका|किंग्स्टन|जमैका रेगे संगीत की जन्मभूमि है।
हंगरी|बुडापेस्ट|डेन्यूब नदी बुडापेस्ट को बुडा और पेस्ट में बाँटती है।
चेकिया|प्राग|प्राग का क़िला दुनिया के सबसे बड़े क़िला-परिसरों में से एक है।
आइसलैंड|रेकजाविक|रेकजाविक किसी संप्रभु देश की सबसे उत्तरी राजधानी है।
इंडोनेशिया|जकार्ता|इंडोनेशिया 17,000 से ज़्यादा द्वीपों से मिलकर बना है।
रोमानिया|बुखारेस्ट|बुखारेस्ट का संसद भवन दुनिया की सबसे बड़ी प्रशासनिक इमारतों में से एक है।
बुल्गारिया|सोफिया|सिरिलिक वर्णमाला का विकास मध्यकालीन बुल्गारिया में हुआ था।
लिथुआनिया|विल्नियस|लिथुआनिया तीन बाल्टिक देशों में सबसे बड़ा है।
एस्टोनिया|तालिन|एस्टोनिया में लोग इंटरनेट से वोट भी दे सकते हैं।
लातविया|रीगा|रीगा में यूरोप के सबसे बड़े आर्ट नूवो इमारत संग्रहों में से एक है।
लक्ज़मबर्ग|लक्ज़मबर्ग सिटी|लक्ज़मबर्ग यूरोप के सबसे छोटे देशों में से एक है।
नाइजर|नियामे|नाइजर का नाम नाइजर नदी पर पड़ा है।
आर्मेनिया|येरेवान|आर्मेनिया ने 301 ईस्वी में ईसाई धर्म को राजधर्म बनाया, ऐसा करने वाला पहला देश।
सिएरा लियोन|फ्रीटाउन|फ्रीटाउन की स्थापना 1792 में आज़ाद कराए गए दासों के घर के रूप में हुई थी।
माली|बामाको|माली का टिम्बकटू मध्य युग में शिक्षा का प्रसिद्ध केंद्र था।
गिनी|कोनाक्री|नाइजर नदी गिनी से निकलती है।
सेनेगल|डकार|डकार अफ़्रीकी महाद्वीप की मुख्य भूमि की सबसे पश्चिमी राजधानी है।
घाना|अक्रा|घाना 1957 में औपनिवेशिक शासन से आज़ाद होने वाला सहारा के दक्षिण का पहला अफ़्रीकी देश था।
कैमरून|याउंडे|कैमरून को अपने विविध नज़ारों की वजह से "छोटा अफ़्रीका" कहा जाता है।
कोट दीवोआर|यामुसुक्रो|राजधानी यामुसुक्रो है, पर सबसे बड़ा शहर अबिजान है।
चाड|एनजामेना|चाड झील, जिससे देश को नाम मिला, पिछले दशकों में काफ़ी सिकुड़ गई है।
गैबॉन|लिब्रेविल|लिब्रेविल का फ़्रांसीसी में मतलब "आज़ाद शहर" है।
मेडागास्कर|अंतानानारिवो|मेडागास्कर दुनिया का चौथा सबसे बड़ा द्वीप है।
बुर्किना फ़ासो|वागादुगु|बुर्किना फ़ासो का मतलब "ईमानदार लोगों की धरती" है।
मॉरीशस|पोर्ट लुई|डोडो पक्षी, जो अब लुप्त हो चुका है, सिर्फ़ मॉरीशस में रहता था।
बोलीविया|सुक्रे|सुक्रे संवैधानिक राजधानी है, जबकि सरकार का केंद्र ला पाज़ है।
इक्वाडोर|क्विटो|इक्वाडोर का नाम भूमध्य रेखा (इक्वेटर) पर पड़ा है, जो इसके ऊपर से गुज़रती है।
वेनेज़ुएला|काराकास|वेनेज़ुएला का एंजेल फ़ॉल्स दुनिया का सबसे ऊँचा झरना है।
पैराग्वे|असुन्सियोन|पैराग्वे दक्षिण अमेरिका के सिर्फ़ दो ज़मीन से घिरे देशों में से एक है।
कोस्टा रिका|सैन होज़े|कोस्टा रिका ने 1948 में अपनी सेना खत्म कर दी थी।
ग्वाटेमाला|ग्वाटेमाला सिटी|ग्वाटेमाला में प्राचीन माया शहर तिकाल है।
कुवैत|कुवैत सिटी|कुवैत का दीनार दुनिया की सबसे क़ीमती मुद्राओं में से एक है।
यमन|सना|सना दुनिया के सबसे पुराने लगातार बसे शहरों में से एक है।
म्यांमार|नेपीडॉ|म्यांमार ने 2006 में अपनी राजधानी नेपीडॉ बनाई।
अफ़ग़ानिस्तान|काबुल|हिंदू कुश पर्वत अफ़ग़ानिस्तान से होकर गुज़रते हैं।
बहरीन|मनामा|बहरीन 30 से ज़्यादा द्वीपों से बना देश है।
भूटान|थिम्पू|भूटान अपनी तरक्की सकल राष्ट्रीय खुशी से मापता है।
ब्रुनेई|बंदर सेरी बेगवान|ब्रुनेई बोर्नियो द्वीप पर है और यहाँ सुल्तान का शासन है।
कंबोडिया|नोम पेन्ह|कंबोडिया का अंकोर वाट दुनिया का सबसे बड़ा धार्मिक स्मारक है।
जॉर्जिया|त्बिलिसी|जॉर्जिया दुनिया के सबसे पुराने शराब बनाने वाले इलाक़ों में से एक है।
ईरान|तेहरान|ईरान को पहले फ़ारस कहा जाता था।
इराक़|बग़दाद|प्राचीन मेसोपोटामिया, पहली सभ्यताओं में से एक, आज के इराक़ में था।
इज़राइल|यरूशलेम|मृत सागर, जो इज़राइल और जॉर्डन के बीच है, धरती का सबसे निचला भूभाग है।
जॉर्डन|अम्मान|पत्थर में तराशा गुलाबी शहर पेट्रा जॉर्डन में है।
कज़ाख़्स्तान|अस्ताना|कज़ाख़्स्तान दुनिया का सबसे बड़ा ज़मीन से घिरा देश है।
किर्गिस्तान|बिश्केक|किर्गिस्तान का लगभग 90 प्रतिशत हिस्सा पहाड़ों से ढका है।
लाओस|वियनतियाने|लाओस दक्षिण-पूर्व एशिया का अकेला ज़मीन से घिरा देश है।
लेबनान|बेरूत|लेबनान के झंडे का देवदार का पेड़ देश का प्रतीक है।
मलेशिया|क्वालालंपुर|क्वालालंपुर की पेट्रोनास टावर 1998 से 2004 तक दुनिया की सबसे ऊँची इमारतें थीं।
मालदीव|माले|मालदीव दुनिया का सबसे निचला देश है, समुद्र तल से औसतन सिर्फ़ 1.5 मीटर ऊपर।
मंगोलिया|उलानबातर|उलानबातर दुनिया की सबसे ठंडी राजधानी है।
नेपाल|काठमांडू|धरती का सबसे ऊँचा पर्वत माउंट एवरेस्ट नेपाल की सीमा पर है।
उत्तर कोरिया|प्योंगयांग|उत्तर और दक्षिण कोरिया कोरियाई प्रायद्वीप साझा करते हैं।
ओमान|मस्कट|ओमान लोबान के लिए जाना जाता है, जो एक खुशबूदार राल है।
क़तर|दोहा|क़तर ने 2022 में फ़ीफ़ा विश्व कप की मेज़बानी की।
सिंगापुर|सिंगापुर|सिंगापुर एक शहर भी है और देश भी।
श्रीलंका|श्री जयवर्धनेपुरा कोट्टे|श्रीलंका अपनी चाय के लिए मशहूर है, जिसे पहले सीलोन चाय कहते थे।
सीरिया|दमिश्क|दमिश्क दुनिया के सबसे पुराने लगातार बसे शहरों में से एक है।
ताजिकिस्तान|दुशांबे|ताजिकिस्तान का 90 प्रतिशत से ज़्यादा हिस्सा पहाड़ है।
तिमोर-लेस्ते|दिली|तिमोर-लेस्ते दुनिया के सबसे नए देशों में से एक है, 2002 से आज़ाद।
तुर्कमेनिस्तान|अश्गाबात|तुर्कमेनिस्तान अपने अख़ाल-टेके घोड़ों के लिए मशहूर है।
उज़्बेकिस्तान|ताशकंद|सिल्क रोड के शहर समरकंद और बुख़ारा उज़्बेकिस्तान में हैं।
अज़रबैजान|बाकू|बाकू को "हवाओं का शहर" कहा जाता है।
साइप्रस|निकोसिया|साइप्रस भूमध्य सागर का तीसरा सबसे बड़ा द्वीप है।
अल्बानिया|तिराना|अल्बानिया को "चीलों की धरती" कहा जाता है।
अंडोरा|अंडोरा ला वेला|अंडोरा ला वेला यूरोप की सबसे ऊँची राजधानियों में से एक है।
बेलारूस|मिन्स्क|बेलारूस के बेलोवेज़्स्काया जंगल में यूरोपीय बाइसन रहते हैं।
बोस्निया और हर्ज़ेगोविना|साराएवो|साराएवो ने 1984 के शीतकालीन ओलंपिक की मेज़बानी की थी।
क्रोएशिया|ज़ाग्रेब|क्रोएशिया में 1,000 से ज़्यादा द्वीप हैं।
माल्टा|वैलेटा|माल्टा दुनिया के सबसे छोटे और सबसे घनी आबादी वाले देशों में से एक है।
मोल्दोवा|किशिनाउ|मोल्दोवा में दुनिया के सबसे बड़े भूमिगत वाइन तहख़ानों में से एक है।
मोनाको|मोनाको|मोनाको वैटिकन सिटी के बाद दुनिया का दूसरा सबसे छोटा देश है।
मोंटेनेग्रो|पोड्गोरिका|मोंटेनेग्रो का मतलब "काला पर्वत" है।
उत्तर मैसेडोनिया|स्कोप्जे|मदर टेरेसा का जन्म स्कोप्जे में हुआ था।
सैन मैरिनो|सैन मैरिनो|सैन मैरिनो दुनिया के सबसे पुराने गणराज्यों में से एक है।
सर्बिया|बेलग्रेड|बेलग्रेड यूरोप के सबसे पुराने शहरों में से एक है।
स्लोवाकिया|ब्रातिस्लावा|ब्रातिस्लावा अकेली राजधानी है जो दो दूसरे देशों की सीमा को छूती है।
स्लोवेनिया|ल्यूब्लियाना|आधे से ज़्यादा स्लोवेनिया जंगलों से ढका है।
लिकटेंस्टीन|वादुज़|लिकटेंस्टीन दुनिया के सिर्फ़ दो दोहरे ज़मीन से घिरे देशों में से एक है।
वैटिकन सिटी|वैटिकन सिटी|वैटिकन सिटी दुनिया का सबसे छोटा देश है।
अल्जीरिया|अल्जीयर्स|अल्जीरिया अफ़्रीका का सबसे बड़ा देश है।
अंगोला|लुआंडा|अंगोला की राजभाषा पुर्तगाली है।
बेनिन|पोर्टो-नोवो|बेनिन की राजधानी पोर्टो-नोवो है, पर सबसे बड़ा शहर कोतोनू है।
बोत्सवाना|गैबोरोन|बोत्सवाना में ओकावांगो डेल्टा है, जो एक विशाल अंदरूनी डेल्टा है।
बुरुंडी|गितेगा|बुरुंडी अफ़्रीका के सबसे छोटे देशों में से एक है।
केप वर्डे|प्राया|केप वर्डे अटलांटिक महासागर में द्वीपों का समूह है।
मध्य अफ़्रीकी गणराज्य|बांगुई|मध्य अफ़्रीकी गणराज्य अफ़्रीका के बीचों-बीच है।
कोमोरोस|मोरोनी|कोमोरोस हिंद महासागर में ज्वालामुखी द्वीपों वाला देश है।
कांगो गणराज्य|ब्राज़ाविल|ब्राज़ाविल और किंशासा नदी के आर-पार दुनिया की सबसे नज़दीकी राजधानियों में से हैं।
कांगो लोकतांत्रिक गणराज्य|किंशासा|कांगो लोकतांत्रिक गणराज्य में दुनिया के सबसे बड़े वर्षावनों में से एक है।
जिबूती|जिबूती|जिबूती की असल झील धरती की सबसे नमकीन झीलों में से एक है।
इक्वेटोरियल गिनी|मलाबो|इक्वेटोरियल गिनी अफ़्रीका का अकेला देश है जहाँ स्पेनिश राजभाषा है।
इरिट्रिया|अस्मारा|अस्मारा यूनेस्को विश्व धरोहर शहर है, जो अपनी आर्ट डेको इमारतों के लिए जाना जाता है।
एस्वातिनी|म्बाबाने|एस्वातिनी को 2018 तक स्वाज़ीलैंड कहा जाता था।
गाम्बिया|बंजुल|गाम्बिया अफ़्रीका की मुख्य भूमि का सबसे छोटा देश है।
गिनी-बिसाऊ|बिसाऊ|गिनी-बिसाऊ कभी पुर्तगाल का उपनिवेश था।
लेसोथो|मसेरू|लेसोथो चारों तरफ़ से दक्षिण अफ़्रीका से घिरा है।
लाइबेरिया|मोनरोविया|मोनरोविया का नाम अमेरिकी राष्ट्रपति जेम्स मोनरो पर पड़ा।
लीबिया|त्रिपोली|लीबिया का ज़्यादातर हिस्सा सहारा रेगिस्तान से ढका है।
मलावी|लिलोंग्वे|मलावी झील में दुनिया की किसी भी झील से ज़्यादा मछली प्रजातियाँ हैं।
मॉरिटानिया|नूआकशॉट|मॉरिटानिया की प्रसिद्ध लौह-अयस्क ट्रेन दो किलोमीटर से भी लंबी होती है।
मोज़ांबिक|मापुतो|मोज़ांबिक का हिंद महासागर पर लंबा तट है।
नामीबिया|विंडहोक|नामीबिया में दुनिया का सबसे पुराना रेगिस्तान, नामिब, है।
रवांडा|किगाली|रवांडा को "हज़ार पहाड़ियों की धरती" कहा जाता है।
साओ टोमे और प्रिंसिपे|साओ टोमे|साओ टोमे और प्रिंसिपे अफ़्रीका के सबसे छोटे देशों में से एक है, जो द्वीपों से बना है।
सेशेल्स|विक्टोरिया|सेशेल्स हिंद महासागर में 115 द्वीपों से बना है।
सोमालिया|मोगादिशू|सोमालिया का तट अफ़्रीका की मुख्य भूमि में सबसे लंबा है।
दक्षिण अफ़्रीका|प्रिटोरिया|दक्षिण अफ़्रीका की तीन राजधानियाँ हैं: प्रिटोरिया, केप टाउन और ब्लूमफ़ॉन्टेन।
दक्षिण सूडान|जूबा|दक्षिण सूडान दुनिया का सबसे नया देश है, 2011 से आज़ाद।
सूडान|खार्तूम|नील की दो धाराएँ, ब्लू नाइल और व्हाइट नाइल, खार्तूम में मिलती हैं।
तंज़ानिया|डोडोमा|अफ़्रीका का सबसे ऊँचा पर्वत किलिमंजारो तंज़ानिया में है।
टोगो|लोमे|टोगो दुनिया के सबसे संकरे देशों में से एक है।
ट्यूनीशिया|ट्यूनिस|प्राचीन कार्थेज आज के ट्यूनिस के पास था।
युगांडा|कंपाला|नील नदी का स्रोत परंपरागत रूप से युगांडा के जिंजा के पास माना जाता है।
ज़ाम्बिया|लुसाका|विक्टोरिया फ़ॉल्स, दुनिया के सबसे बड़े झरनों में से एक, ज़ाम्बिया और ज़िम्बाब्वे के बीच है।
ज़िम्बाब्वे|हरारे|ग्रेट ज़िम्बाब्वे मध्य युग का एक विशाल पत्थर का शहर था।
एंटीगुआ और बारबुडा|सेंट जॉन्स|माना जाता है कि एंटीगुआ और बारबुडा में 365 समुद्र तट हैं, साल के हर दिन के लिए एक।
बहामास|नासाउ|बहामास में 700 से ज़्यादा द्वीप हैं।
बारबाडोस|ब्रिजटाउन|गायिका रिहाना का जन्म बारबाडोस में हुआ।
बेलीज़|बेलमोपान|बेलीज़ में उत्तरी गोलार्ध की सबसे बड़ी बैरियर रीफ़ है।
डोमिनिका|रोसो|डोमिनिका को कैरेबियन का "प्रकृति द्वीप" कहा जाता है।
डोमिनिकन गणराज्य|सैंटो डोमिंगो|सैंटो डोमिंगो अमेरिका की सबसे पुरानी स्थायी यूरोपीय बस्ती है।
अल सल्वाडोर|सैन साल्वाडोर|अल सल्वाडोर मध्य अमेरिका का सबसे छोटा देश है।
ग्रेनेडा|सेंट जॉर्ज|ग्रेनेडा को "मसालों का द्वीप" कहते हैं क्योंकि यहाँ बहुत जायफल उगता है।
गुयाना|जॉर्जटाउन|गुयाना को "कई जलधाराओं की धरती" कहा जाता है।
हैती|पोर्ट-ओ-प्रिंस|हैती 1804 में आज़ाद हुआ और अश्वेत लोगों के नेतृत्व वाला दुनिया का पहला गणराज्य बना।
होंडुरास|तेगुसिगाल्पा|माया शहर कोपान होंडुरास में है।
निकारागुआ|मानागुआ|निकारागुआ में मध्य अमेरिका की सबसे बड़ी झील, निकारागुआ झील, है।
पनामा|पनामा सिटी|पनामा नहर अटलांटिक और प्रशांत महासागर को जोड़ती है।
सेंट किट्स और नेविस|बास्तेर|सेंट किट्स और नेविस अमेरिका महाद्वीपों का सबसे छोटा देश है।
सेंट लूसिया|कैस्ट्रीज़|सेंट लूसिया एक महिला के नाम पर रखा गया दुनिया का अकेला देश माना जाता है।
सेंट विंसेंट और ग्रेनेडाइंस|किंग्सटाउन|सेंट विंसेंट और ग्रेनेडाइंस एक मुख्य द्वीप और कई छोटे द्वीपों से बना है।
सूरीनाम|परामारिबो|सूरीनाम दक्षिण अमेरिका का सबसे छोटा देश है।
त्रिनिदाद और टोबैगो|पोर्ट ऑफ़ स्पेन|त्रिनिदाद और टोबैगो में स्टीलपैन का जन्म हुआ, जो तेल के ड्रमों से बना वाद्य है।
उरुग्वे|मोंटेवीडियो|उरुग्वे ने 1930 में पहला फ़ीफ़ा विश्व कप जीता था।
फ़िजी|सुवा|फ़िजी 330 से ज़्यादा द्वीपों से बना है।
किरिबाती|तरावा|किरिबाती अकेला देश है जो चारों गोलार्धों में फैला है।
मार्शल द्वीप|माजुरो|मार्शल द्वीप 29 प्रवाल एटोलों से मिलकर बना है।
माइक्रोनेशिया|पालिकिर|माइक्रोनेशिया 600 से ज़्यादा द्वीपों से बना है।
नाउरू|यारेन|नाउरू दुनिया का सबसे छोटा द्वीपीय देश है।
पलाउ|नगेरुलमुद|पलाउ में एक झील है जिसमें हानिरहित जेलीफ़िश के साथ तैर सकते हैं।
पापुआ न्यू गिनी|पोर्ट मोरेस्बी|पापुआ न्यू गिनी में 800 से ज़्यादा भाषाएँ बोली जाती हैं।
समोआ|अपिया|समोआ ने 2011 में अंतर्राष्ट्रीय तिथि रेखा पार करके एक पूरा दिन छोड़ दिया था।
सोलोमन द्वीप|होनियारा|सोलोमन द्वीप में लगभग 1,000 द्वीप हैं।
टोंगा|नुकुअलोफ़ा|टोंगा प्रशांत द्वीपों का अकेला राजतंत्र है।
तुवालू|फ़ुनाफ़ुति|तुवालू दुनिया के सबसे छोटे देशों में से एक है।
वनुआतु|पोर्ट विला|वनुआतु बंजी जंपिंग की जन्मभूमि है, जो वहाँ की "लैंड डाइविंग" परंपरा से निकली।
""".trimIndent()

    private val esRaw = """
India|Nueva Delhi|India es el país más poblado del mundo.
Japón|Tokio|Japón está formado por más de 6.800 islas.
Francia|París|Francia es el país más visitado del mundo.
Alemania|Berlín|Alemania hace frontera con nueve países.
Italia|Roma|El Vaticano, el país más pequeño del mundo, está dentro de Roma.
Brasil|Brasilia|Brasil tiene la mayor parte de la selva amazónica.
Canadá|Ottawa|Canadá tiene la costa más larga de todos los países.
EE. UU.|Washington D. C.|Estados Unidos tiene 50 estados.
Reino Unido|Londres|Big Ben es el nombre de la campana, no de la torre del reloj.
Australia|Canberra|Sídney no es la capital de Australia. Lo es Canberra.
China|Pekín|China tiene la Gran Muralla, construida durante muchos siglos.
Rusia|Moscú|Rusia abarca once husos horarios.
México|Ciudad de México|Ciudad de México está construida sobre un antiguo lago.
España|Madrid|España celebra cada año La Tomatina, una fiesta de lanzar tomates.
Argentina|Buenos Aires|El tango nació en la región de Buenos Aires.
Nigeria|Abuya|Nigeria es el país más poblado de África.
Egipto|El Cairo|La Gran Pirámide de Guiza está en Egipto.
Turquía|Ankara|Estambul está en dos continentes, pero la capital es Ankara.
Arabia Saudita|Riad|Arabia Saudita no tiene ríos permanentes.
Corea del Sur|Seúl|Corea del Sur es la cuna del K-pop y del kimchi.
Tailandia|Bangkok|El nombre completo de Bangkok es de los más largos del mundo.
Pakistán|Islamabad|El K2, la segunda montaña más alta del mundo, está en la frontera de Pakistán.
Bangladés|Daca|Cox's Bazar es una de las playas naturales más largas del mundo.
Suecia|Estocolmo|Los Premios Nobel se entregan cada año en Estocolmo.
Noruega|Oslo|Noruega es famosa por sus profundos fiordos.
Finlandia|Helsinki|Finlandia tiene casi 188.000 lagos.
Dinamarca|Copenhague|La bandera de Dinamarca es de las más antiguas aún en uso.
Suiza|Berna|Suiza tiene cuatro idiomas nacionales.
Países Bajos|Ámsterdam|Gran parte de los Países Bajos está bajo el nivel del mar.
Bélgica|Bruselas|Bélgica es famosa por su chocolate, gofres y patatas fritas.
Polonia|Varsovia|Marie Curie nació en Varsovia.
Grecia|Atenas|Los primeros Juegos Olímpicos modernos se celebraron en Atenas en 1896.
Portugal|Lisboa|Lisboa es una de las capitales más antiguas de Europa.
Irlanda|Dublín|A Irlanda se la llama la Isla Esmeralda.
Austria|Viena|Viena es conocida como la Ciudad de la Música.
Ucrania|Kiev|Ucrania es el segundo país más grande de Europa por superficie.
Colombia|Bogotá|Colombia es uno de los mayores productores de café del mundo.
Perú|Lima|Machu Picchu, la antigua ciudad inca, está en Perú.
Chile|Santiago|Chile es uno de los países más largos y estrechos de la Tierra.
Cuba|La Habana|Cuba es la isla más grande del Caribe.
Kenia|Nairobi|Cada año enormes manadas de ñus cruzan hacia el Masái Mara en Kenia.
Etiopía|Adís Abeba|Se considera que el café nació en Etiopía.
Marruecos|Rabat|La Universidad de Al-Qarawiyyin, en Fez, es una de las más antiguas del mundo.
Nueva Zelanda|Wellington|Nueva Zelanda ha tenido durante mucho tiempo más ovejas que personas.
Vietnam|Hanói|Vietnam es uno de los mayores exportadores de café del mundo.
Filipinas|Manila|Filipinas está formada por más de 7.000 islas.
EAU|Abu Dabi|El Burj Khalifa de Dubái es el edificio más alto del mundo.
Jamaica|Kingston|Jamaica es la cuna de la música reggae.
Hungría|Budapest|El Danubio divide Budapest en dos partes: Buda y Pest.
Chequia|Praga|El Castillo de Praga es uno de los mayores complejos de castillos del mundo.
Islandia|Reikiavik|Reikiavik es la capital soberana más al norte del mundo.
Indonesia|Yakarta|Indonesia está formada por más de 17.000 islas.
Rumanía|Bucarest|El Palacio del Parlamento de Bucarest es uno de los mayores edificios administrativos del mundo.
Bulgaria|Sofía|El alfabeto cirílico se desarrolló en la Bulgaria medieval.
Lituania|Vilna|Lituania es el mayor de los tres países bálticos.
Estonia|Tallin|En Estonia se puede votar por internet.
Letonia|Riga|Riga tiene una de las mayores colecciones de edificios modernistas de Europa.
Luxemburgo|Luxemburgo|Luxemburgo es uno de los países más pequeños de Europa.
Níger|Niamey|Níger lleva el nombre del río Níger.
Armenia|Ereván|Armenia fue el primer país en adoptar el cristianismo como religión oficial, en el año 301.
Sierra Leona|Freetown|Freetown se fundó en 1792 como hogar para esclavos liberados.
Malí|Bamako|Tombuctú, en Malí, fue un famoso centro de estudio en la Edad Media.
Guinea|Conakry|El río Níger nace en Guinea.
Senegal|Dakar|Dakar es la capital más occidental de la África continental.
Ghana|Acra|Ghana fue el primer país del África subsahariana en independizarse del dominio colonial, en 1957.
Camerún|Yaundé|A Camerún se le llama «África en miniatura» por la variedad de sus paisajes.
Costa de Marfil|Yamusukro|La capital es Yamusukro, pero la ciudad más grande es Abiyán.
Chad|Yamena|El lago Chad, que da nombre al país, se ha reducido mucho en las últimas décadas.
Gabón|Libreville|Libreville significa «ciudad libre» en francés.
Madagascar|Antananarivo|Madagascar es la cuarta isla más grande del mundo.
Burkina Faso|Uagadugú|Burkina Faso significa «tierra de hombres íntegros».
Mauricio|Port Louis|El dodo, un ave hoy extinta, vivió solo en Mauricio.
Bolivia|Sucre|Sucre es la capital constitucional y La Paz es la sede del gobierno.
Ecuador|Quito|Ecuador debe su nombre al ecuador, que lo atraviesa.
Venezuela|Caracas|El Salto Ángel, en Venezuela, es la cascada más alta del mundo.
Paraguay|Asunción|Paraguay es uno de los dos únicos países sin salida al mar de Sudamérica.
Costa Rica|San José|Costa Rica abolió su ejército en 1948.
Guatemala|Ciudad de Guatemala|En Guatemala está la antigua ciudad maya de Tikal.
Kuwait|Kuwait|El dinar kuwaití es una de las monedas más valiosas del mundo.
Yemen|Saná|Saná es una de las ciudades habitadas de forma continua más antiguas del mundo.
Myanmar|Naipyidó|Myanmar trasladó su capital a Naipyidó en 2006.
Afganistán|Kabul|La cordillera del Hindu Kush atraviesa Afganistán.
Baréin|Manama|Baréin es un país insular formado por más de 30 islas.
Bután|Timbu|Bután mide su progreso con la Felicidad Nacional Bruta.
Brunéi|Bandar Seri Begawan|Brunéi está en la isla de Borneo y lo gobierna un sultán.
Camboya|Nom Pen|Angkor Wat, en Camboya, es el mayor monumento religioso del mundo.
Georgia|Tiflis|Georgia es una de las regiones vinícolas más antiguas del mundo.
Irán|Teherán|Irán se conocía antes como Persia.
Irak|Bagdad|La antigua Mesopotamia, una de las primeras civilizaciones, estaba en el actual Irak.
Israel|Jerusalén|El mar Muerto, compartido por Israel y Jordania, es el punto más bajo de tierra firme.
Jordania|Amán|Petra, la ciudad rosada tallada en la roca, está en Jordania.
Kazajistán|Astaná|Kazajistán es el mayor país sin salida al mar del mundo.
Kirguistán|Biskek|Cerca del 90 % de Kirguistán son montañas.
Laos|Vientián|Laos es el único país sin salida al mar del sudeste asiático.
Líbano|Beirut|El cedro de la bandera del Líbano es un símbolo del país.
Malasia|Kuala Lumpur|Las Torres Petronas de Kuala Lumpur fueron los edificios más altos del mundo de 1998 a 2004.
Maldivas|Malé|Maldivas es el país más bajo del mundo, con solo 1,5 metros sobre el nivel del mar de media.
Mongolia|Ulán Bator|Ulán Bator es la capital más fría del mundo.
Nepal|Katmandú|El monte Everest, la montaña más alta de la Tierra, está en la frontera de Nepal.
Corea del Norte|Pionyang|Corea del Norte y Corea del Sur comparten la península de Corea.
Omán|Mascate|Omán es famoso por el incienso, una resina aromática.
Catar|Doha|Catar fue sede del Mundial de la FIFA en 2022.
Singapur|Singapur|Singapur es a la vez una ciudad y un país.
Sri Lanka|Sri Jayawardenepura Kotte|Sri Lanka es famosa por su té, antes llamado té de Ceilán.
Siria|Damasco|Damasco es una de las ciudades habitadas de forma continua más antiguas del mundo.
Tayikistán|Dusambé|Más del 90 % de Tayikistán son montañas.
Timor Oriental|Dili|Timor Oriental es uno de los países más jóvenes del mundo, independiente desde 2002.
Turkmenistán|Asjabad|Turkmenistán es famoso por sus caballos akhal-teke.
Uzbekistán|Taskent|Las ciudades de la Ruta de la Seda Samarcanda y Bujará están en Uzbekistán.
Azerbaiyán|Bakú|A Bakú se le llama la Ciudad de los Vientos.
Chipre|Nicosia|Chipre es la tercera isla más grande del Mediterráneo.
Albania|Tirana|A Albania se le llama la Tierra de las Águilas.
Andorra|Andorra la Vieja|Andorra la Vieja es una de las capitales más altas de Europa.
Bielorrusia|Minsk|En Bielorrusia, el bosque de Belovézhskaya alberga al bisonte europeo.
Bosnia y Herzegovina|Sarajevo|Sarajevo fue sede de los Juegos Olímpicos de Invierno de 1984.
Croacia|Zagreb|Croacia tiene más de 1.000 islas.
Malta|La Valeta|Malta es uno de los países más pequeños y densamente poblados del mundo.
Moldavia|Chisináu|Moldavia tiene una de las bodegas subterráneas más grandes del mundo.
Mónaco|Mónaco|Mónaco es el segundo país más pequeño del mundo, después del Vaticano.
Montenegro|Podgorica|Montenegro significa Montaña Negra.
Macedonia del Norte|Skopie|La Madre Teresa nació en Skopie.
San Marino|San Marino|San Marino es una de las repúblicas más antiguas del mundo.
Serbia|Belgrado|Belgrado es una de las ciudades más antiguas de Europa.
Eslovaquia|Bratislava|Bratislava es la única capital que limita con otros dos países.
Eslovenia|Liubliana|Más de la mitad de Eslovenia está cubierta de bosques.
Liechtenstein|Vaduz|Liechtenstein es uno de los dos únicos países del mundo doblemente sin salida al mar.
Ciudad del Vaticano|Ciudad del Vaticano|El Vaticano es el país más pequeño del mundo.
Argelia|Argel|Argelia es el país más grande de África.
Angola|Luanda|El idioma oficial de Angola es el portugués.
Benín|Porto Novo|La capital de Benín es Porto Novo, pero la ciudad más grande es Cotonú.
Botsuana|Gaborone|En Botsuana está el delta del Okavango, un enorme delta interior.
Burundi|Gitega|Burundi es uno de los países más pequeños de África.
Cabo Verde|Praia|Cabo Verde es un archipiélago en el océano Atlántico.
República Centroafricana|Bangui|La República Centroafricana está en el centro de África.
Comoras|Moroni|Comoras es un país de islas volcánicas en el océano Índico.
República del Congo|Brazzaville|Brazzaville y Kinshasa son dos de las capitales más cercanas del mundo, frente a frente a ambos lados de un río.
República Democrática del Congo|Kinsasa|La República Democrática del Congo tiene una de las mayores selvas tropicales del mundo.
Yibuti|Yibuti|El lago Assal, en Yibuti, es uno de los lagos más salados de la Tierra.
Guinea Ecuatorial|Malabo|Guinea Ecuatorial es el único país de África con el español como lengua oficial.
Eritrea|Asmara|Asmara es una ciudad Patrimonio Mundial de la UNESCO famosa por sus edificios art déco.
Esuatini|Mbabane|Esuatini se llamó Suazilandia hasta 2018.
Gambia|Banjul|Gambia es el país más pequeño de la África continental.
Guinea-Bisáu|Bisáu|Guinea-Bisáu fue una colonia portuguesa.
Lesoto|Maseru|Lesoto está completamente rodeado por Sudáfrica.
Liberia|Monrovia|Monrovia lleva el nombre del presidente estadounidense James Monroe.
Libia|Trípoli|Libia está cubierta en su mayor parte por el desierto del Sáhara.
Malaui|Lilongüe|El lago Malaui tiene más especies de peces que ningún otro lago del mundo.
Mauritania|Nuakchot|El famoso tren de mineral de hierro de Mauritania mide más de dos kilómetros.
Mozambique|Maputo|Mozambique tiene una larga costa en el océano Índico.
Namibia|Windhoek|Namibia tiene el desierto más antiguo del mundo, el Namib.
Ruanda|Kigali|A Ruanda se le llama el País de las Mil Colinas.
Santo Tomé y Príncipe|Santo Tomé|Santo Tomé y Príncipe es uno de los países más pequeños de África y está formado por islas.
Seychelles|Victoria|Seychelles está formada por 115 islas en el océano Índico.
Somalia|Mogadiscio|Somalia tiene la costa más larga de la África continental.
Sudáfrica|Pretoria|Sudáfrica tiene tres capitales: Pretoria, Ciudad del Cabo y Bloemfontein.
Sudán del Sur|Yuba|Sudán del Sur es el país más joven del mundo, independiente desde 2011.
Sudán|Jartum|Los dos Nilos, el Azul y el Blanco, se juntan en Jartum.
Tanzania|Dodoma|El Kilimanjaro, la montaña más alta de África, está en Tanzania.
Togo|Lomé|Togo es uno de los países más estrechos del mundo.
Túnez|Túnez|La antigua Cartago estaba cerca de la actual Túnez.
Uganda|Kampala|Se suele situar el nacimiento del Nilo cerca de Jinja, en Uganda.
Zambia|Lusaka|Las cataratas Victoria, de las mayores del mundo, las comparten Zambia y Zimbabue.
Zimbabue|Harare|Gran Zimbabue fue una enorme ciudad de piedra medieval.
Antigua y Barbuda|Saint John's|Se dice que Antigua y Barbuda tiene 365 playas, una para cada día del año.
Bahamas|Nasáu|Bahamas tiene más de 700 islas.
Barbados|Bridgetown|La cantante Rihanna nació en Barbados.
Belice|Belmopán|Belice tiene la mayor barrera de coral del hemisferio norte.
Dominica|Roseau|A Dominica se le llama la Isla de la Naturaleza del Caribe.
República Dominicana|Santo Domingo|Santo Domingo es el asentamiento europeo permanente más antiguo de América.
El Salvador|San Salvador|El Salvador es el país más pequeño de Centroamérica.
Granada|Saint George|A Granada se le llama la Isla de las Especias porque produce mucha nuez moscada.
Guyana|Georgetown|A Guyana se le llama la Tierra de Muchas Aguas.
Haití|Puerto Príncipe|Haití fue la primera república del mundo dirigida por personas negras, independiente en 1804.
Honduras|Tegucigalpa|La ciudad maya de Copán está en Honduras.
Nicaragua|Managua|Nicaragua tiene el lago más grande de Centroamérica, el lago de Nicaragua.
Panamá|Ciudad de Panamá|El canal de Panamá une los océanos Atlántico y Pacífico.
San Cristóbal y Nieves|Basseterre|San Cristóbal y Nieves es el país más pequeño de América.
Santa Lucía|Castries|Santa Lucía es el único país del mundo que lleva el nombre de una mujer.
San Vicente y las Granadinas|Kingstown|San Vicente y las Granadinas tiene una isla principal y muchas pequeñas.
Surinam|Paramaribo|Surinam es el país más pequeño de Sudamérica.
Trinidad y Tobago|Puerto España|En Trinidad y Tobago nació el steelpan, un instrumento hecho con barriles de petróleo.
Uruguay|Montevideo|Uruguay ganó el primer Mundial de la FIFA en 1930.
Fiyi|Suva|Fiyi está formada por más de 330 islas.
Kiribati|Tarawa|Kiribati es el único país que está en los cuatro hemisferios.
Islas Marshall|Majuro|Las Islas Marshall están formadas por 29 atolones de coral.
Micronesia|Palikir|Micronesia está formada por más de 600 islas.
Nauru|Yaren|Nauru es el país insular más pequeño del mundo.
Palaos|Ngerulmud|En Palaos hay un lago lleno de medusas inofensivas con las que se puede nadar.
Papúa Nueva Guinea|Port Moresby|En Papúa Nueva Guinea se hablan más de 800 idiomas.
Samoa|Apia|Samoa se saltó un día entero en 2011 al cruzar la línea internacional de cambio de fecha.
Islas Salomón|Honiara|Las Islas Salomón tienen casi 1.000 islas.
Tonga|Nukualofa|Tonga es la única monarquía de las islas del Pacífico.
Tuvalu|Funafuti|Tuvalu es uno de los países más pequeños del mundo.
Vanuatu|Port Vila|Vanuatu es la cuna del puenting, nacido de la tradición del salto de la tierra.
""".trimIndent()

    private val frRaw = """
Inde|New Delhi|L'Inde est le pays le plus peuplé du monde.
Japon|Tokyo|Le Japon est composé de plus de 6 800 îles.
France|Paris|La France est le pays le plus visité au monde.
Allemagne|Berlin|L'Allemagne a des frontières avec neuf pays.
Italie|Rome|Le Vatican, plus petit pays du monde, se trouve dans Rome.
Brésil|Brasilia|Le Brésil abrite la majeure partie de la forêt amazonienne.
Canada|Ottawa|Le Canada a la plus longue côte de tous les pays.
États-Unis|Washington D.C.|Les États-Unis comptent 50 États.
Royaume-Uni|Londres|Big Ben est le nom de la cloche, pas de la tour.
Australie|Canberra|Sydney n'est pas la capitale de l'Australie. C'est Canberra.
Chine|Pékin|La Chine possède la Grande Muraille, construite sur plusieurs siècles.
Russie|Moscou|La Russie s'étend sur onze fuseaux horaires.
Mexique|Mexico|Mexico est construite sur un ancien lac.
Espagne|Madrid|L'Espagne organise chaque année La Tomatina, une bataille de tomates.
Argentine|Buenos Aires|Le tango est né dans la région de Buenos Aires.
Nigéria|Abuja|Le Nigéria est le pays le plus peuplé d'Afrique.
Égypte|Le Caire|La Grande Pyramide de Gizeh se trouve en Égypte.
Turquie|Ankara|Istanbul est sur deux continents, mais la capitale est Ankara.
Arabie saoudite|Riyad|L'Arabie saoudite n'a aucun cours d'eau permanent.
Corée du Sud|Séoul|La Corée du Sud est le pays de la K-pop et du kimchi.
Thaïlande|Bangkok|Le nom complet de Bangkok est l'un des plus longs du monde.
Pakistan|Islamabad|Le K2, deuxième plus haut sommet du monde, est à la frontière du Pakistan.
Bangladesh|Dacca|Cox's Bazar est l'une des plus longues plages naturelles du monde.
Suède|Stockholm|Les prix Nobel sont remis chaque année à Stockholm.
Norvège|Oslo|Norvège est célèbre pour ses fjords profonds.
Finlande|Helsinki|La Finlande compte près de 188 000 lacs.
Danemark|Copenhague|Le drapeau danois est l'un des plus anciens encore utilisés.
Suisse|Berne|La Suisse a quatre langues nationales.
Pays-Bas|Amsterdam|Une grande partie des Pays-Bas est sous le niveau de la mer.
Belgique|Bruxelles|La Belgique est célèbre pour son chocolat, ses gaufres et ses frites.
Pologne|Varsovie|Marie Curie est née à Varsovie.
Grèce|Athènes|Les premiers Jeux olympiques modernes ont eu lieu à Athènes en 1896.
Portugal|Lisbonne|Lisbonne est l'une des plus anciennes capitales d'Europe.
Irlande|Dublin|L'Irlande est surnommée l'île d'Émeraude.
Autriche|Vienne|Vienne est connue comme la ville de la musique.
Ukraine|Kiev|L'Ukraine est le deuxième plus grand pays d'Europe par sa superficie.
Colombie|Bogota|La Colombie est l'un des plus grands producteurs de café.
Pérou|Lima|Le Machu Picchu, ancienne cité inca, se trouve au Pérou.
Chili|Santiago|Le Chili est l'un des pays les plus longs et les plus étroits du monde.
Cuba|La Havane|Cuba est la plus grande île des Caraïbes.
Kenya|Nairobi|Chaque année, d'immenses troupeaux de gnous traversent vers le Masai Mara, au Kenya.
Éthiopie|Addis-Abeba|L'Éthiopie est considérée comme le berceau du café.
Maroc|Rabat|L'université Al Quaraouiyine à Fès, au Maroc, est l'une des plus anciennes du monde.
Nouvelle-Zélande|Wellington|La Nouvelle-Zélande a longtemps compté plus de moutons que d'habitants.
Vietnam|Hanoï|Le Vietnam est l'un des plus grands exportateurs de café.
Philippines|Manille|Les Philippines comptent plus de 7 000 îles.
Émirats arabes unis|Abou Dhabi|La tour Burj Khalifa de Dubaï est le plus haut bâtiment du monde.
Jamaïque|Kingston|La Jamaïque est le berceau de la musique reggae.
Hongrie|Budapest|Le Danube sépare Budapest en deux parties : Buda et Pest.
Tchéquie|Prague|Le château de Prague est l'un des plus grands ensembles de châteaux du monde.
Islande|Reykjavik|Reykjavik est la capitale souveraine la plus au nord du monde.
Indonésie|Jakarta|L'Indonésie compte plus de 17 000 îles.
Roumanie|Bucarest|Le Palais du Parlement à Bucarest est l'un des plus grands bâtiments administratifs du monde.
Bulgarie|Sofia|L'alphabet cyrillique a été développé dans la Bulgarie médiévale.
Lituanie|Vilnius|La Lituanie est le plus grand des trois pays baltes.
Estonie|Tallinn|En Estonie, on peut voter par internet.
Lettonie|Riga|Riga possède l'une des plus grandes collections de bâtiments Art nouveau d'Europe.
Luxembourg|Luxembourg|Le Luxembourg est l'un des plus petits pays d'Europe.
Niger|Niamey|Le Niger porte le nom du fleuve Niger.
Arménie|Erevan|L'Arménie fut le premier pays à adopter le christianisme comme religion d'État, en 301.
Sierra Leone|Freetown|Freetown a été fondée en 1792 pour accueillir des esclaves libérés.
Mali|Bamako|Tombouctou, au Mali, était un célèbre centre du savoir au Moyen Âge.
Guinée|Conakry|Le fleuve Niger prend sa source en Guinée.
Sénégal|Dakar|Dakar est la capitale la plus à l'ouest de l'Afrique continentale.
Ghana|Accra|Le Ghana fut le premier pays d'Afrique subsaharienne à obtenir son indépendance coloniale, en 1957.
Cameroun|Yaoundé|Le Cameroun est surnommé « l'Afrique en miniature » pour la variété de ses paysages.
Côte d'Ivoire|Yamoussoukro|La capitale est Yamoussoukro, mais la plus grande ville est Abidjan.
Tchad|N'Djamena|Le lac Tchad, qui a donné son nom au pays, a beaucoup rétréci ces dernières décennies.
Gabon|Libreville|Libreville signifie « ville libre ».
Madagascar|Antananarivo|Madagascar est la quatrième plus grande île du monde.
Burkina Faso|Ouagadougou|Burkina Faso signifie « pays des hommes intègres ».
Maurice|Port-Louis|Le dodo, un oiseau aujourd'hui disparu, ne vivait qu'à Maurice.
Bolivie|Sucre|Sucre est la capitale constitutionnelle, tandis que La Paz est le siège du gouvernement.
Équateur|Quito|L'Équateur doit son nom à la ligne de l'équateur qui le traverse.
Venezuela|Caracas|Le Salto Angel, au Venezuela, est la plus haute chute d'eau du monde.
Paraguay|Asunción|Le Paraguay est l'un des deux seuls pays d'Amérique du Sud sans accès à la mer.
Costa Rica|San José|Le Costa Rica a aboli son armée en 1948.
Guatemala|Guatemala|Le Guatemala abrite l'ancienne cité maya de Tikal.
Koweït|Koweït|Le dinar koweïtien est l'une des monnaies les plus fortes du monde.
Yémen|Sanaa|Sanaa est l'une des plus anciennes villes habitées en continu au monde.
Myanmar|Naypyidaw|Myanmar a déplacé sa capitale à Naypyidaw en 2006.
Afghanistan|Kaboul|La chaîne de l'Hindou Kouch traverse l'Afghanistan.
Bahreïn|Manama|Bahreïn est un pays insulaire de plus de 30 îles.
Bhoutan|Thimphou|Le Bhoutan mesure son progrès par le Bonheur national brut.
Brunei|Bandar Seri Begawan|Brunei est sur l'île de Bornéo et est dirigé par un sultan.
Cambodge|Phnom Penh|Angkor Vat, au Cambodge, est le plus grand monument religieux du monde.
Géorgie|Tbilissi|La Géorgie est l'une des plus anciennes régions viticoles du monde.
Iran|Téhéran|L'Iran s'appelait autrefois la Perse.
Irak|Bagdad|L'ancienne Mésopotamie, l'une des premières civilisations, se trouvait dans l'Irak actuel.
Israël|Jérusalem|La mer Morte, partagée par Israël et la Jordanie, est le point le plus bas des terres émergées.
Jordanie|Amman|Pétra, la cité rose taillée dans la roche, se trouve en Jordanie.
Kazakhstan|Astana|Le Kazakhstan est le plus grand pays sans accès à la mer du monde.
Kirghizistan|Bichkek|Environ 90 % du Kirghizistan est couvert de montagnes.
Laos|Vientiane|Le Laos est le seul pays d'Asie du Sud-Est sans accès à la mer.
Liban|Beyrouth|Le cèdre du drapeau du Liban est un symbole du pays.
Malaisie|Kuala Lumpur|Les tours Petronas de Kuala Lumpur furent les plus hautes du monde de 1998 à 2004.
Maldives|Malé|Les Maldives sont le pays le plus bas du monde, à environ 1,5 mètre au-dessus de la mer en moyenne.
Mongolie|Oulan-Bator|Oulan-Bator est la capitale la plus froide du monde.
Népal|Katmandou|Le mont Everest, plus haute montagne du monde, est à la frontière du Népal.
Corée du Nord|Pyongyang|La Corée du Nord et la Corée du Sud se partagent la péninsule coréenne.
Oman|Mascate|Oman est connu pour l'encens, une résine parfumée.
Qatar|Doha|Le Qatar a accueilli la Coupe du monde de la FIFA en 2022.
Singapour|Singapour|Singapour est à la fois une ville et un pays.
Sri Lanka|Sri Jayawardenepura Kotte|Le Sri Lanka est célèbre pour son thé, autrefois appelé thé de Ceylan.
Syrie|Damas|Damas est l'une des plus anciennes villes habitées en continu au monde.
Tadjikistan|Douchanbé|Plus de 90 % du Tadjikistan est montagneux.
Timor oriental|Dili|Le Timor oriental est l'un des plus jeunes pays du monde, indépendant depuis 2002.
Turkménistan|Achgabat|Le Turkménistan est célèbre pour ses chevaux akhal-téké.
Ouzbékistan|Tachkent|Les cités de la route de la soie Samarcande et Boukhara sont en Ouzbékistan.
Azerbaïdjan|Bakou|Bakou est surnommée la Ville des vents.
Chypre|Nicosie|Chypre est la troisième plus grande île de la Méditerranée.
Albanie|Tirana|L'Albanie est surnommée le pays des Aigles.
Andorre|Andorre-la-Vieille|Andorre-la-Vieille est l'une des capitales les plus hautes d'Europe.
Biélorussie|Minsk|En Biélorussie, la forêt de Bielovège abrite le bison d'Europe.
Bosnie-Herzégovine|Sarajevo|Sarajevo a accueilli les Jeux olympiques d'hiver de 1984.
Croatie|Zagreb|La Croatie compte plus de 1 000 îles.
Malte|La Valette|Malte est l'un des plus petits pays du monde et l'un des plus densément peuplés.
Moldavie|Chisinau|La Moldavie possède l'une des plus grandes caves à vin souterraines du monde.
Monaco|Monaco|Monaco est le deuxième plus petit pays du monde, après le Vatican.
Monténégro|Podgorica|Monténégro signifie Montagne noire.
Macédoine du Nord|Skopje|Mère Teresa est née à Skopje.
Saint-Marin|Saint-Marin|Saint-Marin est l'une des plus anciennes républiques du monde.
Serbie|Belgrade|Belgrade est l'une des plus anciennes villes d'Europe.
Slovaquie|Bratislava|Bratislava est la seule capitale à toucher la frontière de deux autres pays.
Slovénie|Ljubljana|Plus de la moitié de la Slovénie est couverte de forêts.
Liechtenstein|Vaduz|Le Liechtenstein est l'un des deux seuls pays doublement enclavés du monde.
Vatican|Vatican|Le Vatican est le plus petit pays du monde.
Algérie|Alger|L'Algérie est le plus grand pays d'Afrique.
Angola|Luanda|La langue officielle de l'Angola est le portugais.
Bénin|Porto-Novo|La capitale du Bénin est Porto-Novo, mais la plus grande ville est Cotonou.
Botswana|Gaborone|Le Botswana abrite le delta de l'Okavango, un immense delta intérieur.
Burundi|Gitega|Le Burundi est l'un des plus petits pays d'Afrique.
Cap-Vert|Praia|Le Cap-Vert est un archipel de l'océan Atlantique.
République centrafricaine|Bangui|La République centrafricaine se trouve au centre de l'Afrique.
Comores|Moroni|Les Comores sont un pays d'îles volcaniques de l'océan Indien.
République du Congo|Brazzaville|Brazzaville et Kinshasa sont deux des capitales les plus proches du monde, face à face de part et d'autre du fleuve.
République démocratique du Congo|Kinshasa|La République démocratique du Congo abrite l'une des plus grandes forêts tropicales du monde.
Djibouti|Djibouti|Le lac Assal, à Djibouti, est l'un des lacs les plus salés de la Terre.
Guinée équatoriale|Malabo|La Guinée équatoriale est le seul pays d'Afrique où l'espagnol est langue officielle.
Érythrée|Asmara|Asmara est une ville classée à l'UNESCO, connue pour ses bâtiments Art déco.
Eswatini|Mbabane|L'Eswatini s'appelait Swaziland jusqu'en 2018.
Gambie|Banjul|La Gambie est le plus petit pays d'Afrique continentale.
Guinée-Bissau|Bissau|La Guinée-Bissau était une colonie portugaise.
Lesotho|Maseru|Le Lesotho est entièrement entouré par l'Afrique du Sud.
Libéria|Monrovia|Monrovia porte le nom du président américain James Monroe.
Libye|Tripoli|La Libye est en grande partie couverte par le désert du Sahara.
Malawi|Lilongwe|Le lac Malawi compte plus d'espèces de poissons que tout autre lac du monde.
Mauritanie|Nouakchott|Le célèbre train de minerai de fer de Mauritanie mesure plus de deux kilomètres.
Mozambique|Maputo|Le Mozambique possède une longue côte sur l'océan Indien.
Namibie|Windhoek|La Namibie abrite le plus ancien désert du monde, le Namib.
Rwanda|Kigali|Le Rwanda est surnommé le pays des mille collines.
Sao Tomé-et-Principe|São Tomé|Sao Tomé-et-Principe est l'un des plus petits pays d'Afrique, formé d'îles.
Seychelles|Victoria|Les Seychelles comptent 115 îles dans l'océan Indien.
Somalie|Mogadiscio|La Somalie a la plus longue côte de l'Afrique continentale.
Afrique du Sud|Pretoria|L'Afrique du Sud a trois capitales : Pretoria, Le Cap et Bloemfontein.
Soudan du Sud|Djouba|Le Soudan du Sud est le plus jeune pays du monde, indépendant depuis 2011.
Soudan|Khartoum|Les deux Nils, le Nil Bleu et le Nil Blanc, se rejoignent à Khartoum.
Tanzanie|Dodoma|Le Kilimandjaro, plus haute montagne d'Afrique, se trouve en Tanzanie.
Togo|Lomé|Le Togo est l'un des pays les plus étroits du monde.
Tunisie|Tunis|L'ancienne Carthage se trouvait près de l'actuelle Tunis.
Ouganda|Kampala|On situe traditionnellement la source du Nil près de Jinja, en Ouganda.
Zambie|Lusaka|Les chutes Victoria, parmi les plus grandes du monde, sont partagées par la Zambie et le Zimbabwe.
Zimbabwe|Harare|Le Grand Zimbabwe était une immense cité de pierre médiévale.
Antigua-et-Barbuda|Saint John's|On dit qu'Antigua-et-Barbuda a 365 plages, une pour chaque jour de l'année.
Bahamas|Nassau|Les Bahamas comptent plus de 700 îles.
Barbade|Bridgetown|La chanteuse Rihanna est née à la Barbade.
Belize|Belmopan|Le Belize possède la plus grande barrière de corail de l'hémisphère nord.
Dominique|Roseau|La Dominique est surnommée l'île de la Nature des Caraïbes.
République dominicaine|Saint-Domingue|Saint-Domingue est la plus ancienne ville européenne permanente des Amériques.
Salvador|San Salvador|Le Salvador est le plus petit pays d'Amérique centrale.
Grenade|Saint-Georges|La Grenade est surnommée l'île aux épices, car elle produit beaucoup de noix de muscade.
Guyana|Georgetown|Le Guyana est surnommé le pays des nombreuses eaux.
Haïti|Port-au-Prince|Haïti fut la première république dirigée par des Noirs, indépendante en 1804.
Honduras|Tégucigalpa|La cité maya de Copán se trouve au Honduras.
Nicaragua|Managua|Le Nicaragua abrite le plus grand lac d'Amérique centrale, le lac Nicaragua.
Panama|Panama|Le canal de Panama relie l'océan Atlantique à l'océan Pacifique.
Saint-Christophe-et-Niévès|Basseterre|Saint-Christophe-et-Niévès est le plus petit pays des Amériques.
Sainte-Lucie|Castries|Sainte-Lucie est le seul pays du monde qui porte le nom d'une femme.
Saint-Vincent-et-les-Grenadines|Kingstown|Saint-Vincent-et-les-Grenadines compte une île principale et de nombreuses petites îles.
Suriname|Paramaribo|Le Suriname est le plus petit pays d'Amérique du Sud.
Trinité-et-Tobago|Port-d'Espagne|Le steelpan, instrument fabriqué à partir de bidons de pétrole, est né à Trinité-et-Tobago.
Uruguay|Montevideo|L'Uruguay a remporté la première Coupe du monde de la FIFA en 1930.
Fidji|Suva|Les Fidji comptent plus de 330 îles.
Kiribati|Tarawa|Kiribati est le seul pays situé dans les quatre hémisphères.
Îles Marshall|Majuro|Les Îles Marshall sont formées de 29 atolls de corail.
Micronésie|Palikir|La Micronésie compte plus de 600 îles.
Nauru|Yaren|Nauru est le plus petit pays insulaire du monde.
Palaos|Ngerulmud|Les Palaos ont un lac plein de méduses inoffensives avec lesquelles on peut nager.
Papouasie-Nouvelle-Guinée|Port Moresby|En Papouasie-Nouvelle-Guinée, on parle plus de 800 langues.
Samoa|Apia|Les Samoa ont sauté une journée entière en 2011 en passant de l'autre côté de la ligne de changement de date.
Îles Salomon|Honiara|Les Îles Salomon comptent près de 1 000 îles.
Tonga|Nukuʻalofa|Les Tonga sont la seule monarchie des îles du Pacifique.
Tuvalu|Funafuti|Tuvalu est l'un des plus petits pays du monde.
Vanuatu|Port-Vila|Le Vanuatu est le berceau du saut à l'élastique, né de la tradition du plongeon terrestre.
""".trimIndent()

    private fun parse(raw: String): List<CountryText> =
        raw.split('\n').map { line ->
            val p = line.split('|')
            CountryText(
                name = p.getOrElse(0) { "" },
                capital = p.getOrElse(1) { "" },
                fact = p.getOrElse(2) { "" }
            )
        }

    private val parsed: Map<String, List<CountryText>> by lazy {
        mapOf("hi" to parse(hiRaw), "es" to parse(esRaw), "fr" to parse(frRaw))
    }

    fun name(lang: String, index: Int): String =
        parsed[lang]?.getOrNull(index)?.name ?: CountryCatalog.countries[index].name

    fun capital(lang: String, index: Int): String =
        parsed[lang]?.getOrNull(index)?.capital ?: CountryCatalog.countries[index].capital

    fun fact(lang: String, index: Int): String =
        parsed[lang]?.getOrNull(index)?.fact ?: CountryCatalog.countries[index].fact
}
