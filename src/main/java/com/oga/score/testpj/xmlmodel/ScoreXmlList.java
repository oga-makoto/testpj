package com.oga.score.testpj.xmlmodel;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "Scores")
@XmlAccessorType(XmlAccessType.FIELD)
public class ScoreXmlList {
  @XmlElement(name = "ScoreXml")
  private List<ScoreXml> scores;

  public List<ScoreXml> getScores() {
    return scores;
  }

  public void setScores(List<ScoreXml> scores) {
    this.scores = scores;
  }
}
