package com.github.TKnudsen.currency.transform;

/**
 * <p>
 * Every currency code OpenExchangeRates supports (plus a handful of
 * unofficial/alternative ones it also reports on). The authoritative
 * enumeration {@link com.github.TKnudsen.currency.transform.CurrenciesCurrencyConversionTransform}
 * resolves arbitrary currency strings into, and {@code CurrencyTransform}
 * ultimately looks rates up by.
 * </p>
 *
 * lookup currencies at
 * https://docs.openexchangerates.org/docs/supported-currencies
 *
 * AED United Arab Emirates Dirham
 * 
 * AFN Afghan Afghani
 * 
 * ALL Albanian Lek
 * 
 * AMD Armenian Dram
 * 
 * ANG Netherlands Antillean Guilder
 * 
 * AOA Angolan Kwanza
 * 
 * ARS Argentine Peso
 * 
 * AUD Australian Dollar
 * 
 * AWG Aruban Florin
 * 
 * AZN Azerbaijani Manat
 * 
 * BAM Bosnia-Herzegovina Convertible Mark
 * 
 * BBD Barbadian Dollar
 * 
 * BDT Bangladeshi Taka
 * 
 * BGN Bulgarian Lev
 * 
 * BHD Bahraini Dinar
 * 
 * BIF Burundian Franc
 * 
 * BMD Bermudan Dollar
 * 
 * BND Brunei Dollar
 * 
 * BOB Bolivian Boliviano
 * 
 * BRL Brazilian Real
 * 
 * BSD Bahamian Dollar
 * 
 * BTC Bitcoin
 * 
 * BTN Bhutanese Ngultrum
 * 
 * BWP Botswanan Pula
 * 
 * BYN Belarusian Ruble
 * 
 * BYR Belarusian Ruble (pre-2016)
 * 
 * BZD Belize Dollar
 * 
 * CAD Canadian Dollar
 * 
 * CDF Congolese Franc
 * 
 * CHF Swiss Franc
 * 
 * CLF Chilean Unit of Account (UF)
 * 
 * CLP Chilean Peso
 * 
 * CNH Chinese Yuan (Offshore)
 * 
 * CNY Chinese Yuan
 * 
 * COP Colombian Peso
 * 
 * CRC Costa Rican Colon
 * 
 * CUC Cuban Convertible Peso
 * 
 * CUP Cuban Peso
 * 
 * CVE Cape Verdean Escudo
 * 
 * CZK Czech Republic Koruna
 * 
 * DJF Djiboutian Franc
 * 
 * DKK Danish Krone
 * 
 * DOP Dominican Peso
 * 
 * DZD Algerian Dinar
 * 
 * EEK Estonian Kroon
 * 
 * EGP Egyptian Pound
 * 
 * ERN Eritrean Nakfa
 * 
 * ETB Ethiopian Birr
 * 
 * EUR Euro
 * 
 * FJD Fijian Dollar
 * 
 * FKP Falkland Islands Pound
 * 
 * GBP British Pound Sterling
 * 
 * GEL Georgian Lari
 * 
 * GGP Guernsey Pound
 * 
 * GHS Ghanaian Cedi
 * 
 * GIP Gibraltar Pound
 * 
 * GMD Gambian Dalasi
 * 
 * GNF Guinean Franc
 * 
 * GTQ Guatemalan Quetzal
 * 
 * GYD Guyanaese Dollar
 * 
 * HKD Hong Kong Dollar
 * 
 * HNL Honduran Lempira
 * 
 * HRK Croatian Kuna
 * 
 * HTG Haitian Gourde
 * 
 * HUF Hungarian Forint
 * 
 * IDR Indonesian Rupiah
 * 
 * ILS Israeli New Sheqel
 * 
 * IMP Manx pound
 * 
 * INR Indian Rupee
 * 
 * IQD Iraqi Dinar
 * 
 * IRR Iranian Rial
 * 
 * ISK Icelandic Krona
 * 
 * JEP Jersey Pound
 * 
 * JMD Jamaican Dollar
 * 
 * JOD Jordanian Dinar
 * 
 * JPY Japanese Yen
 * 
 * KES Kenyan Shilling
 * 
 * KGS Kyrgystani Som
 * 
 * KHR Cambodian Riel
 * 
 * KMF Comorian Franc
 * 
 * KPW North Korean Won
 * 
 * KRW South Korean Won
 * 
 * KWD Kuwaiti Dinar
 * 
 * KYD Cayman Islands Dollar
 * 
 * KZT Kazakhstani Tenge
 * 
 * LAK Laotian Kip
 * 
 * LBP Lebanese Pound
 * 
 * LKR Sri Lankan Rupee
 * 
 * LRD Liberian Dollar
 * 
 * LSL Lesotho Loti
 * 
 * LYD Libyan Dinar
 * 
 * MAD Moroccan Dirham
 * 
 * MDL Moldovan Leu
 * 
 * MGA Malagasy Ariary
 * 
 * MKD Macedonian Denar
 * 
 * MMK Myanma Kyat
 * 
 * MNT Mongolian Tugrik
 * 
 * MOP Macanese Pataca
 * 
 * MRO Mauritanian Ouguiya
 * 
 * MTL Maltese Lira
 * 
 * MUR Mauritian Rupee
 * 
 * MVR Maldivian Rufiyaa
 * 
 * MWK Malawian Kwacha
 * 
 * MXN Mexican Peso
 * 
 * MYR Malaysian Ringgit
 * 
 * MZN Mozambican Metical
 * 
 * NAD Namibian Dollar
 * 
 * NGN Nigerian Naira
 * 
 * NIO Nicaraguan Cordoba
 * 
 * NOK Norwegian Krone
 * 
 * NPR Nepalese Rupee
 * 
 * NZD New Zealand Dollar
 * 
 * OMR Omani Rial
 * 
 * PAB Panamanian Balboa
 * 
 * PEN Peruvian Nuevo Sol
 * 
 * PGK Papua New Guinean Kina
 * 
 * PHP Philippine Peso
 * 
 * PKR Pakistani Rupee
 * 
 * PLN Polish Zloty
 * 
 * PYG Paraguayan Guarani
 * 
 * QAR Qatari Rial
 * 
 * RON Romanian Leu
 * 
 * RSD Serbian Dinar
 * 
 * RUB Russian Ruble
 * 
 * RWF Rwandan Franc
 * 
 * SAR Saudi Riyal
 * 
 * SBD Solomon Islands Dollar
 * 
 * SCR Seychellois Rupee
 * 
 * SDG Sudanese Pound
 * 
 * SEK Swedish Krona
 * 
 * SGD Singapore Dollar
 * 
 * SHP Saint Helena Pound
 * 
 * SLL Sierra Leonean Leone
 * 
 * SOS Somali Shilling
 * 
 * SRD Surinamese Dollar
 * 
 * SSP South Sudanese Pound
 * 
 * STD Sao Tome and Principe Dobra
 * 
 * SVC Salvadoran Colon
 * 
 * SYP Syrian Pound
 * 
 * SZL Swazi Lilangeni
 * 
 * THB Thai Baht
 * 
 * TJS Tajikistani Somoni
 * 
 * TMT Turkmenistani Manat
 * 
 * TND Tunisian Dinar
 * 
 * TOP Tongan Paanga
 * 
 * TRY Turkish Lira
 * 
 * TTD Trinidad and Tobago Dollar
 * 
 * TWD New Taiwan Dollar
 * 
 * TZS Tanzanian Shilling
 * 
 * UAH Ukrainian Hryvnia
 * 
 * UGX Ugandan Shilling
 * 
 * USD United States Dollar
 * 
 * UYU Uruguayan Peso
 * 
 * UZS Uzbekistan Som
 * 
 * VEF Venezuelan Bolivar Fuerte
 * 
 * VND Vietnamese Dong
 * 
 * VUV Vanuatu Vatu
 * 
 * WST Samoan Tala
 * 
 * XAF CFA Franc BEAC
 * 
 * XAG Silver (troy ounce)
 * 
 * XAU Gold (troy ounce)
 * 
 * XCD East Caribbean Dollar
 * 
 * XDR Special Drawing Rights
 * 
 * XOF CFA Franc BCEAO
 * 
 * XPD Palladium Ounce
 * 
 * XPF CFP Franc
 * 
 * XPT Platinum Ounce
 * 
 * YER Yemeni Rial
 * 
 * ZAR South African Rand
 * 
 * ZAC South African Cent (rand / 100)
 * 
 * ZMK Zambian Kwacha (pre-2013)
 * 
 * ZMW Zambian Kwacha
 * 
 * 
 * Unofficial, Black Market and Alternative Digital Currencies
 * 
 * 
 * BCN ByteCoin
 * 
 * BTS BitShares
 * 
 * DASH Dash
 * 
 * DOGE DogeCoin
 * 
 * EAC EarthCoin
 * 
 * EMC Emercoin
 * 
 * ETH Etherium
 * 
 * FCT Factom
 * 
 * FTC Feathercoin
 * 
 * LD Linden Dollar
 * 
 * LTC LiteCoin
 * 
 * NMC Namecoin
 * 
 * NVC NovaCoin
 * 
 * NXT Nxt
 * 
 * PPC Peercoin
 * 
 * STR Stellar
 * 
 * VTC VertCoin
 * 
 * XCP Counterparty
 * 
 * XEM Nem
 * 
 * XMR Monero
 * 
 * XPM Primecoin
 * 
 * XRP Ripple
 * 
 * VEF_BLKMKT Venezuelan Bolivar (Black Market)
 * 
 * VEF_SIMADI Venezuelan Bolivar (SIMADI)"
 *
 * @version 1.0
 * @since 2022
 */
public enum Currencies {
	AED, AFN, ALL, AMD, ANG, AOA, ARS, AUD, AWG, AZN, BAM, BBD, BDT, BGN, BHD, BIF, BMD, BND, BOB, BRL, BSD, BTC, BTN,
	BWP, BYR, BZD, CAD, CDF, CHF, CLF, CLP, CNH, CNY, COP, CRC, CUP, CVE, CZK, DJF, DKK, DOP, DZD, EEK, EGP, ERN, ETB,
	EUR, FJD, FKP, GBP, GEL, GHS, GIP, GMD, GNF, GTQ, GYD, HKD, HNL, HRK, HTG, HUF, IDR, ILS, INR, IQD, IRR, ISK, JEP,
	JMD, JOD, JPY, KES, KGS, KHR, KMF, KPW, KRW, KWD, KYD, KZT, LAK, LBP, LKR, LRD, LSL, LTL, LVL, LYD, MAD, MDL, MGA,
	MKD, MMK, MNT, MOP, MRO, MTL, MUR, MVR, MWK, MXN, MYR, MZN, NAD, NGN, NIO, NOK, NPR, NZD, OMR, PAB, PEN, PGK, PHP,
	PKR, PLN, PYG, QAR, RON, RSD, RUB, RWF, SAR, SBD, SCR, SDG, SEK, SGD, SHP, SLL, SOS, SRD, STD, SVC, SYP, SZL, THB,
	TJS, TMT, TND, TOP, TRY, TTD, TWD, TZS, UAH, UGX, USD, UYU, UZS, VEF, VND, VUV, WST, XAF, XAG, XAU, XCD, XDR, XOF,
	XPF, YER, ZAR, ZAC, ZMK, ZMW, ZWL;

	public static boolean contains(String test) {
		for (Currencies c : Currencies.values())
			if (c.name().equals(test))
				return true;

		return false;
	}

	public static Currencies retrieveEnum(String test) {
		for (Currencies c : Currencies.values())
			if (c.name().equals(test))
				return c;

		return null;
	}
}
