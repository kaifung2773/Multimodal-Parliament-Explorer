

   
/* Apache UIMA v3 - First created by JCasGen Tue Mar 18 16:16:24 CET 2025 */

package de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type;
 

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;

import org.apache.uima.cas.impl.CASImpl;
import org.apache.uima.cas.impl.TypeImpl;
import org.apache.uima.cas.impl.TypeSystemImpl;
import org.apache.uima.jcas.JCas; 
import org.apache.uima.jcas.JCasRegistry;


import org.apache.uima.jcas.cas.FSArray;
import org.apache.uima.jcas.cas.TOP;
import org.apache.uima.jcas.cas.AnnotationBase;


/** 
 * Updated by JCasGen Tue Mar 18 16:16:24 CET 2025
 * XML source: /home/chingis/Desktop/PPR/multimodal_parliament_explorer_8_4/multimodal-parliament-explorer/src/main/resources/desc/types/MyTypes.xml
 * @generated */
public class PlenarySpeech extends AnnotationBase {
 
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static String _TypeName = "org.texttechnologylab.annotation.type.PlenarySpeech";
  
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static int typeIndexID = JCasRegistry.register(PlenarySpeech.class);
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static int type = typeIndexID;
  /** @generated
   * @return index of the type  
   */
  @Override
  public              int getTypeIndexID() {return typeIndexID;}
 
 
  /* *******************
   *   Feature Offsets *
   * *******************/ 
   
  public final static String _FeatName_documentId = "documentId";
  public final static String _FeatName_speakerId = "speakerId";
  public final static String _FeatName_text = "text";
  public final static String _FeatName_protocol = "protocol";
  public final static String _FeatName_agenda = "agenda";
  public final static String _FeatName_textContents = "textContents";


  /* Feature Adjusted Offsets */
  private final static CallSite _FC_documentId = TypeSystemImpl.createCallSite(PlenarySpeech.class, "documentId");
  private final static MethodHandle _FH_documentId = _FC_documentId.dynamicInvoker();
  private final static CallSite _FC_speakerId = TypeSystemImpl.createCallSite(PlenarySpeech.class, "speakerId");
  private final static MethodHandle _FH_speakerId = _FC_speakerId.dynamicInvoker();
  private final static CallSite _FC_text = TypeSystemImpl.createCallSite(PlenarySpeech.class, "text");
  private final static MethodHandle _FH_text = _FC_text.dynamicInvoker();
  private final static CallSite _FC_protocol = TypeSystemImpl.createCallSite(PlenarySpeech.class, "protocol");
  private final static MethodHandle _FH_protocol = _FC_protocol.dynamicInvoker();
  private final static CallSite _FC_agenda = TypeSystemImpl.createCallSite(PlenarySpeech.class, "agenda");
  private final static MethodHandle _FH_agenda = _FC_agenda.dynamicInvoker();
  private final static CallSite _FC_textContents = TypeSystemImpl.createCallSite(PlenarySpeech.class, "textContents");
  private final static MethodHandle _FH_textContents = _FC_textContents.dynamicInvoker();

   
  /** Never called.  Disable default constructor
   * @generated */
  @Deprecated
  @SuppressWarnings ("deprecation")
  protected PlenarySpeech() {/* intentionally empty block */}
    
  /** Internal - constructor used by generator 
   * @generated
   * @param casImpl the CAS this Feature Structure belongs to
   * @param type the type of this Feature Structure 
   */
  public PlenarySpeech(TypeImpl type, CASImpl casImpl) {
    super(type, casImpl);
    readObject();
  }
  
  /** @generated
   * @param jcas JCas to which this Feature Structure belongs 
   */
  public PlenarySpeech(JCas jcas) {
    super(jcas);
    readObject();   
  } 


  /** 
   * <!-- begin-user-doc -->
   * Write your own initialization here
   * <!-- end-user-doc -->
   *
   * @generated modifiable 
   */
  private void readObject() {/*default - does nothing empty block */}
     
 
    
  //*--------------*
  //* Feature: documentId

  /** getter for documentId - gets 
   * @generated
   * @return value of the feature 
   */
  public String getDocumentId() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_documentId));
  }
    
  /** setter for documentId - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setDocumentId(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_documentId), v);
  }    
    
   
    
  //*--------------*
  //* Feature: speakerId

  /** getter for speakerId - gets 
   * @generated
   * @return value of the feature 
   */
  public String getSpeakerId() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_speakerId));
  }
    
  /** setter for speakerId - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setSpeakerId(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_speakerId), v);
  }    
    
   
    
  //*--------------*
  //* Feature: text

  /** getter for text - gets 
   * @generated
   * @return value of the feature 
   */
  public String getText() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_text));
  }
    
  /** setter for text - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setText(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_text), v);
  }    
    
   
    
  //*--------------*
  //* Feature: protocol

  /** getter for protocol - gets 
   * @generated
   * @return value of the feature 
   */
  public Protocol getProtocol() { 
    return (Protocol)(_getFeatureValueNc(wrapGetIntCatchException(_FH_protocol)));
  }
    
  /** setter for protocol - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setProtocol(Protocol v) {
    _setFeatureValueNcWj(wrapGetIntCatchException(_FH_protocol), v);
  }    
    
   
    
  //*--------------*
  //* Feature: agenda

  /** getter for agenda - gets 
   * @generated
   * @return value of the feature 
   */
  public Agenda getAgenda() { 
    return (Agenda)(_getFeatureValueNc(wrapGetIntCatchException(_FH_agenda)));
  }
    
  /** setter for agenda - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setAgenda(Agenda v) {
    _setFeatureValueNcWj(wrapGetIntCatchException(_FH_agenda), v);
  }    
    
   
    
  //*--------------*
  //* Feature: textContents

  /** getter for textContents - gets 
   * @generated
   * @return value of the feature 
   */
  @SuppressWarnings("unchecked")
  public FSArray<TOP> getTextContents() { 
    return (FSArray<TOP>)(_getFeatureValueNc(wrapGetIntCatchException(_FH_textContents)));
  }
    
  /** setter for textContents - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTextContents(FSArray<TOP> v) {
    _setFeatureValueNcWj(wrapGetIntCatchException(_FH_textContents), v);
  }    
    
    
  /** indexed getter for textContents - gets an indexed value - 
   * @generated
   * @param i index in the array to get
   * @return value of the element at index i 
   */
  @SuppressWarnings("unchecked")
  public TOP getTextContents(int i) {
     return (TOP)(((FSArray<TOP>)(_getFeatureValueNc(wrapGetIntCatchException(_FH_textContents)))).get(i));
  } 

  /** indexed setter for textContents - sets an indexed value - 
   * @generated
   * @param i index in the array to set
   * @param v value to set into the array 
   */
  @SuppressWarnings("unchecked")
    public void setTextContents(int i, TOP v) {
    ((FSArray<TOP>)(_getFeatureValueNc(wrapGetIntCatchException(_FH_textContents)))).set(i, v);
  }  
  }

    