

   
/* Apache UIMA v3 - First created by JCasGen Mon Mar 17 16:11:52 CET 2025 */

package org.texttechnologylab.annotation.type;
 

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;

import org.apache.uima.cas.impl.CASImpl;
import org.apache.uima.cas.impl.TypeImpl;
import org.apache.uima.cas.impl.TypeSystemImpl;
import org.apache.uima.jcas.JCas; 
import org.apache.uima.jcas.JCasRegistry;


import org.apache.uima.jcas.cas.AnnotationBase;


/** 
 * Updated by JCasGen Mon Mar 17 16:11:52 CET 2025
 * XML source: /home/chingis/Desktop/PPR/multimodal_parliament_explorer_8_4/multimodal-parliament-explorer/src/main/resources/desc/types/message.xml
 * @generated */
public class Topic extends AnnotationBase {
 
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static String _TypeName = "org.texttechnologylab.annotation.type.Topic";
  
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static int typeIndexID = JCasRegistry.register(Topic.class);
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
   
  public final static String _FeatName_topic = "topic";
  public final static String _FeatName_score = "score";


  /* Feature Adjusted Offsets */
  private final static CallSite _FC_topic = TypeSystemImpl.createCallSite(Topic.class, "topic");
  private final static MethodHandle _FH_topic = _FC_topic.dynamicInvoker();
  private final static CallSite _FC_score = TypeSystemImpl.createCallSite(Topic.class, "score");
  private final static MethodHandle _FH_score = _FC_score.dynamicInvoker();

   
  /** Never called.  Disable default constructor
   * @generated */
  @Deprecated
  @SuppressWarnings ("deprecation")
  protected Topic() {/* intentionally empty block */}
    
  /** Internal - constructor used by generator 
   * @generated
   * @param casImpl the CAS this Feature Structure belongs to
   * @param type the type of this Feature Structure 
   */
  public Topic(TypeImpl type, CASImpl casImpl) {
    super(type, casImpl);
    readObject();
  }
  
  /** @generated
   * @param jcas JCas to which this Feature Structure belongs 
   */
  public Topic(JCas jcas) {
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
  //* Feature: topic

  /** getter for topic - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTopic() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_topic));
  }
    
  /** setter for topic - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTopic(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_topic), v);
  }    
    
   
    
  //*--------------*
  //* Feature: score

  /** getter for score - gets 
   * @generated
   * @return value of the feature 
   */
  public float getScore() { 
    return _getFloatValueNc(wrapGetIntCatchException(_FH_score));
  }
    
  /** setter for score - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setScore(float v) {
    _setFloatValueNfc(wrapGetIntCatchException(_FH_score), v);
  }    
    
  }

    