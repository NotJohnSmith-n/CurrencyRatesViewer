package com.example.currencyratesviewer;

import android.util.Log;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class Parser {
    private static final String TAG = "Parser";

    public static List<Currency> parseXmlData(String xmlData) {
        Log.i(TAG, "parseXmlData method called");
        List<Currency> currencyList = new ArrayList<>();

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            InputSource is = new InputSource(new StringReader(xmlData));
            Document doc = dBuilder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("Cube");

            for (int i = 0; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    if (element.hasAttribute("currency") && element.hasAttribute("rate")) {
                        String code = element.getAttribute("currency");
                        String rate = element.getAttribute("rate");
                        currencyList.add(new Currency(code, rate));
                    }
                }
            }
            Log.i(TAG, "Parsing finished. Items found: " + currencyList.size());

        } catch (Exception e) {
            Log.e(TAG, "Error parsing XML: " + e.getMessage());
        }
        return currencyList;
    }
}