package `in`.digitallabourchowk.app.core.data

import `in`.digitallabourchowk.app.core.model.AppLanguage
import `in`.digitallabourchowk.app.core.model.ServiceCategory

object ServiceCategoryCatalog {
    val all: List<ServiceCategory> = listOf(
        // Construction and finishing — 12
        ServiceCategory("mason","construction","राजमिस्त्री","કડિયા","Mason"),
        ServiceCategory("construction_helper","construction","निर्माण सहायक","બાંધકામ સહાયક","Construction helper"),
        ServiceCategory("plaster_worker","construction","प्लास्टर कारीगर","પ્લાસ્ટર કારીગર","Plaster worker"),
        ServiceCategory("rcc_worker","construction","RCC कारीगर","RCC કારીગર","RCC worker"),
        ServiceCategory("shuttering_carpenter","construction","सेंटरिंग कारीगर","સેન્ટરિંગ કારીગર","Shuttering carpenter"),
        ServiceCategory("bar_bender","construction","सरिया बांधने वाला","સળિયા બાઇન્ડર","Bar bender"),
        ServiceCategory("tile_fitter","construction","टाइल मिस्त्री","ટાઇલ મિસ્ત્રી","Tile fitter"),
        ServiceCategory("marble_fitter","construction","मार्बल मिस्त्री","માર્બલ મિસ્ત્રી","Marble fitter"),
        ServiceCategory("granite_fitter","construction","ग्रेनाइट मिस्त्री","ગ્રેનાઇટ મિસ્ત્રી","Granite fitter"),
        ServiceCategory("painter","construction","पेंटर","પેઇન્ટર","Painter"),
        ServiceCategory("welder","construction","वेल्डर","વેલ્ડર","Welder"),
        ServiceCategory("fabricator","construction","फैब्रिकेटर","ફેબ્રિકેટર","Fabricator"),

        // Electrical and appliances — 10
        ServiceCategory("electrician","electrical","इलेक्ट्रीशियन","ઇલેક્ટ્રિશિયન","Electrician"),
        ServiceCategory("house_wiring","electrical","घर की वायरिंग","ઘરનું વાયરિંગ","House wiring"),
        ServiceCategory("inverter_technician","electrical","इन्वर्टर टेक्नीशियन","ઇન્વર્ટર ટેકનિશિયન","Inverter technician"),
        ServiceCategory("solar_technician","electrical","सोलर टेक्नीशियन","સોલર ટેકનિશિયન","Solar technician"),
        ServiceCategory("cctv_installer","electrical","CCTV इंस्टॉलर","CCTV ઇન્સ્ટોલર","CCTV installer"),
        ServiceCategory("ac_technician","electrical","AC टेक्नीशियन","AC ટેકનિશિયન","AC technician"),
        ServiceCategory("refrigerator_repair","electrical","फ्रिज रिपेयर","ફ્રિજ રિપેર","Refrigerator repair"),
        ServiceCategory("washing_machine_repair","electrical","वॉशिंग मशीन रिपेयर","વોશિંગ મશીન રિપેર","Washing machine repair"),
        ServiceCategory("water_purifier_technician","electrical","वॉटर प्यूरीफायर टेक्नीशियन","વોટર પ્યુરિફાયર ટેકનિશિયન","Water purifier technician"),
        ServiceCategory("geyser_technician","electrical","गीजर टेक्नीशियन","ગીજર ટેકનિશિયન","Geyser technician"),

        // Plumbing and water — 6
        ServiceCategory("plumber","plumbing","प्लंबर","પ્લમ્બર","Plumber"),
        ServiceCategory("borewell_service","plumbing","बोरवेल सर्विस","બોરવેલ સર્વિસ","Borewell service"),
        ServiceCategory("water_motor_repair","plumbing","पानी की मोटर रिपेयर","પાણીની મોટર રિપેર","Water motor repair"),
        ServiceCategory("water_tank_cleaning","plumbing","पानी की टंकी सफाई","પાણીની ટાંકી સફાઈ","Water tank cleaning"),
        ServiceCategory("pipeline_fitter","plumbing","पाइपलाइन फिटिंग","પાઇપલાઇન ફિટિંગ","Pipeline fitter"),
        ServiceCategory("sanitary_fitter","plumbing","सेनेटरी फिटिंग","સેનિટરી ફિટિંગ","Sanitary fitter"),

        // Wood and furniture — 4
        ServiceCategory("carpenter","wood","बढ़ई","સુથાર","Carpenter"),
        ServiceCategory("furniture_maker","wood","फर्नीचर मेकर","ફર્નિચર મેકર","Furniture maker"),
        ServiceCategory("modular_kitchen_fitter","wood","मॉड्यूलर किचन फिटिंग","મોડ્યુલર કિચન ફિટિંગ","Modular kitchen fitter"),
        ServiceCategory("door_window_fitter","wood","दरवाजा-खिड़की फिटिंग","દરવાજા-બારી ફિટિંગ","Door and window fitter"),

        // Home work — 10
        ServiceCategory("house_cleaner","home","घर की सफाई","ઘરની સફાઈ","House cleaner"),
        ServiceCategory("deep_cleaner","home","डीप क्लीनिंग","ડીપ ક્લીનિંગ","Deep cleaner"),
        ServiceCategory("cook","home","रसोइया","રસોઇયા","Cook"),
        ServiceCategory("dishwashing_helper","home","बर्तन सफाई सहायक","વાસણ ધોવાના સહાયક","Dishwashing helper"),
        ServiceCategory("laundry_worker","home","कपड़े धोने का काम","કપડાં ધોવાનું કામ","Laundry worker"),
        ServiceCategory("ironing_worker","home","इस्त्री का काम","ઇસ્ત્રી કામ","Ironing worker"),
        ServiceCategory("housekeeping_staff","home","हाउसकीपिंग स्टाफ","હાઉસકીપિંગ સ્ટાફ","Housekeeping staff"),
        ServiceCategory("babysitting_helper","home","बच्चों की देखभाल","બાળ સંભાળ સહાયક","Childcare helper"),
        ServiceCategory("sofa_cleaner","home","सोफा सफाई","સોફા સફાઈ","Sofa cleaner"),
        ServiceCategory("chimney_cleaner","home","किचन चिमनी सफाई","કિચન ચિમની સફાઈ","Kitchen chimney cleaner"),

        // Outdoor and property — 6
        ServiceCategory("gardener","outdoor","माली","માળી","Gardener"),
        ServiceCategory("gardening_helper","outdoor","बागवानी सहायक","બાગકામ સહાયક","Gardening helper"),
        ServiceCategory("pest_control","outdoor","कीट नियंत्रण सेवा","જીવાત નિયંત્રણ સેવા","Pest control service"),
        ServiceCategory("roof_repair","outdoor","छत की मरम्मत","છત રિપેર","Roof repair"),
        ServiceCategory("waterproofing_worker","outdoor","वॉटरप्रूफिंग कारीगर","વોટરપ્રૂફિંગ કારીગર","Waterproofing worker"),
        ServiceCategory("property_maintenance","outdoor","प्रॉपर्टी मेंटेनेंस","પ્રોપર્ટી મેન્ટેનન્સ","Property maintenance"),

        // Vehicle services — 6
        ServiceCategory("driver","vehicle","ड्राइवर","ડ્રાઇવર","Driver"),
        ServiceCategory("vehicle_mechanic","vehicle","वाहन मैकेनिक","વાહન મિકેનિક","Vehicle mechanic"),
        ServiceCategory("bike_repair","vehicle","बाइक रिपेयर","બાઇક રિપેર","Bike repair"),
        ServiceCategory("car_wash","vehicle","कार वॉश","કાર વોશ","Car wash"),
        ServiceCategory("puncture_repair","vehicle","पंक्चर रिपेयर","પંક્ચર રિપેર","Puncture repair"),
        ServiceCategory("auto_electrician","vehicle","ऑटो इलेक्ट्रिशियन","ઓટો ઇલેક્ટ્રિશિયન","Auto electrician"),

        // Other work — 10
        ServiceCategory("loading_worker","other","लोडिंग मजदूर","લોડિંગ મજૂર","Loading worker"),
        ServiceCategory("unloading_worker","other","अनलोडिंग मजदूर","અનલોડિંગ મજૂર","Unloading worker"),
        ServiceCategory("packing_worker","other","पैकिंग मजदूर","પેકિંગ મજૂર","Packing worker"),
        ServiceCategory("delivery_worker","other","डिलीवरी वर्कर","ડિલિવરી વર્કર","Delivery worker"),
        ServiceCategory("security_guard","other","सिक्योरिटी गार्ड","સિક્યુરિટી ગાર્ડ","Security guard"),
        ServiceCategory("office_assistant","other","ऑफिस सहायक","ઓફિસ સહાયક","Office assistant"),
        ServiceCategory("shop_helper","other","दुकान सहायक","દુકાન સહાયક","Shop helper"),
        ServiceCategory("general_labourer","other","सामान्य मजदूर","સામાન્ય મજૂર","General labourer"),
        ServiceCategory("agricultural_labourer","other","खेती मजदूर","ખેતી મજૂર","Agricultural labourer"),
        ServiceCategory("event_helper","other","कार्यक्रम सहायक","કાર્યક્રમ સહાયક","Event helper")
    )

    fun search(query: String, language: AppLanguage): List<ServiceCategory> {
        val term = query.trim().lowercase()
        if (term.isEmpty()) return all
        return all.filter { category ->
            category.localizedName(language).lowercase().contains(term) ||
                category.nameEn.lowercase().contains(term) ||
                category.id.replace('_', ' ').contains(term)
        }
    }

    fun groupName(groupId: String, language: AppLanguage): String {
        val names = when (groupId) {
            "construction" -> listOf("निर्माण और फिनिशिंग","બાંધકામ અને ફિનિશિંગ","Construction & finishing")
            "electrical" -> listOf("इलेक्ट्रिकल और उपकरण","ઇલેક્ટ્રિકલ અને ઉપકરણો","Electrical & appliances")
            "plumbing" -> listOf("प्लंबिंग और पानी","પ્લમ્બિંગ અને પાણી","Plumbing & water")
            "wood" -> listOf("लकड़ी और फर्नीचर","લાકડું અને ફર્નિચર","Wood & furniture")
            "home" -> listOf("घर के काम","ઘરકામ સેવાઓ","Home services")
            "outdoor" -> listOf("बाहरी और प्रॉपर्टी सेवाएं","આઉટડોર અને પ્રોપર્ટી સેવાઓ","Outdoor & property")
            "vehicle" -> listOf("वाहन सेवाएं","વાહન સેવાઓ","Vehicle services")
            else -> listOf("अन्य काम","અન્ય કામ","Other work")
        }
        return names[language.ordinal]
    }
}
