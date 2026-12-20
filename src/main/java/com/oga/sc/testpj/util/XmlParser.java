package com.oga.sc.testpj.util;

import java.io.StringReader;
import java.util.List;

import com.oga.sc.testpj.xmlmodel.ScoreXml;
import com.oga.sc.testpj.xmlmodel.ScoreXmlList;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class XmlParser {
  public static List<ScoreXml> parseScoreXmlList(String xml) throws JAXBException {
    JAXBContext context = JAXBContext.newInstance(ScoreXmlList.class);
    Unmarshaller unmarshaller = context.createUnmarshaller();
    ScoreXmlList scoreList = (ScoreXmlList) unmarshaller.unmarshal(new StringReader(xml));
    return scoreList.getScores();
  }

}
