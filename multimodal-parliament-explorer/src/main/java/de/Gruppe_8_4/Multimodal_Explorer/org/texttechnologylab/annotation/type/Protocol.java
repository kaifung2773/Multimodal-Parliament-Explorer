

   
/* Apache UIMA v3 - First created by JCasGen Tue Mar 18 16:16:24 CET 2025 */

package de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type;
 

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;

import org.apache.uima.cas.impl.CASImpl;
import org.apache.uima.cas.impl.TypeImpl;
import org.apache.uima.cas.impl.TypeSystemImpl;
import org.apache.uima.jcas.JCas; 
import org.apache.uima.jcas.JCasRegistry;


import org.apache.uima.jcas.cas.AnnotationBase;


/** 
 * Updated by JCasGen Tue Mar 18 16:16:24 CET 2025
 * XML source: /home/chingis/Desktop/PPR/multimodal_parliament_explorer_8_4/multimodal-parliament-explorer/src/main/resources/desc/types/MyTypes.xml
 * @generated */
public class Protocol extends AnnotationBase {
 
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static String _TypeName = "org.texttechnologylab.annotation.type.Protocol";
  
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static int typeIndexID = JCasRegistry.register(Protocol.class);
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
   
  public final static String _FeatName_date = "date";
  public final static String _FeatName_startTime = "startTime";
  public final static String _FeatName_endTime = "endTime";
  public final static String _FeatName_index = "index";
  public final static String _FeatName_titel = "titel";
  public final static String _FeatName_place = "place";
  public final static String _FeatName_wp = "wp";


  /* Feature Adjusted Offsets */
  private final static CallSite _FC_date = TypeSystemImpl.createCallSite(Protocol.class, "date");
  private final static MethodHandle _FH_date = _FC_date.dynamicInvoker();
  private final static CallSite _FC_startTime = TypeSystemImpl.createCallSite(Protocol.class, "startTime");
  private final static MethodHandle _FH_startTime = _FC_startTime.dynamicInvoker();
  private final static CallSite _FC_endTime = TypeSystemImpl.createCallSite(Protocol.class, "endTime");
  private final static MethodHandle _FH_endTime = _FC_endTime.dynamicInvoker();
  private final static CallSite _FC_index = TypeSystemImpl.createCallSite(Protocol.class, "index");
  private final static MethodHandle _FH_index = _FC_index.dynamicInvoker();
  private final static CallSite _FC_titel = TypeSystemImpl.createCallSite(Protocol.class, "titel");
  private final static MethodHandle _FH_titel = _FC_titel.dynamicInvoker();
  private final static CallSite _FC_place = TypeSystemImpl.createCallSite(Protocol.class, "place");
  private final static MethodHandle _FH_place = _FC_place.dynamicInvoker();
  private final static CallSite _FC_wp = TypeSystemImpl.createCallSite(Protocol.class, "wp");
  private final static MethodHandle _FH_wp = _FC_wp.dynamicInvoker();

   
  /** Never called.  Disable default constructor
   * @generated */
  @Deprecated
  @SuppressWarnings ("deprecation")
  protected Protocol() {/* intentionally empty block */}
    
  /** Internal - constructor used by generator 
   * @generated
   * @param casImpl the CAS this Feature Structure belongs to
   * @param type the type of this Feature Structure 
   */
  public Protocol(TypeImpl type, CASImpl casImpl) {
    super(type, casImpl);
    readObject();
  }
  
  /** @generated
   * @param jcas JCas to which this Feature Structure belongs 
   */
  public Protocol(JCas jcas) {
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
  //* Feature: date

  /** getter for date - gets 
   * @generated
   * @return value of the feature 
   */
  public long getDate() { 
    return _getLongValueNc(wrapGetIntCatchException(_FH_date));
  }
    
  /** setter for date - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setDate(long v) {
    _setLongValueNfc(wrapGetIntCatchException(_FH_date), v);
  }    
    
   
    
  //*--------------*
  //* Feature: startTime

  /** getter for startTime - gets 
   * @generated
   * @return value of the feature 
   */
  public long getStartTime() { 
    return _getLongValueNc(wrapGetIntCatchException(_FH_startTime));
  }
    
  /** setter for startTime - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setStartTime(long v) {
    _setLongValueNfc(wrapGetIntCatchException(_FH_startTime), v);
  }    
    
   
    
  //*--------------*
  //* Feature: endTime

  /** getter for endTime - gets 
   * @generated
   * @return value of the feature 
   */
  public long getEndTime() { 
    return _getLongValueNc(wrapGetIntCatchException(_FH_endTime));
  }
    
  /** setter for endTime - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setEndTime(long v) {
    _setLongValueNfc(wrapGetIntCatchException(_FH_endTime), v);
  }    
    
   
    
  //*--------------*
  //* Feature: index

  /** getter for index - gets 
   * @generated
   * @return value of the feature 
   */
  public int getIndex() { 
    return _getIntValueNc(wrapGetIntCatchException(_FH_index));
  }
    
  /** setter for index - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setIndex(int v) {
    _setIntValueNfc(wrapGetIntCatchException(_FH_index), v);
  }    
    
   
    
  //*--------------*
  //* Feature: titel

  /** getter for titel - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTitel() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_titel));
  }
    
  /** setter for titel - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTitel(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_titel), v);
  }    
    
   
    
  //*--------------*
  //* Feature: place

  /** getter for place - gets 
   * @generated
   * @return value of the feature 
   */
  public String getPlace() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_place));
  }
    
  /** setter for place - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setPlace(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_place), v);
  }    
    
   
    
  //*--------------*
  //* Feature: wp

  /** getter for wp - gets 
   * @generated
   * @return value of the feature 
   */
  public int getWp() { 
    return _getIntValueNc(wrapGetIntCatchException(_FH_wp));
  }
    
  /** setter for wp - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setWp(int v) {
    _setIntValueNfc(wrapGetIntCatchException(_FH_wp), v);
  }    
    
  }

    