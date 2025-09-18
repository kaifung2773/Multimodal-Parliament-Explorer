

   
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
public class TextContent extends AnnotationBase {
 
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static String _TypeName = "org.texttechnologylab.annotation.type.TextContent";
  
  /** @generated
   * @ordered 
   */
  @SuppressWarnings ("hiding")
  public final static int typeIndexID = JCasRegistry.register(TextContent.class);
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
   
  public final static String _FeatName_textContentId = "textContentId";
  public final static String _FeatName_textContentSpeakerId = "textContentSpeakerId";
  public final static String _FeatName_textContentText = "textContentText";
  public final static String _FeatName_textContentType = "textContentType";


  /* Feature Adjusted Offsets */
  private final static CallSite _FC_textContentId = TypeSystemImpl.createCallSite(TextContent.class, "textContentId");
  private final static MethodHandle _FH_textContentId = _FC_textContentId.dynamicInvoker();
  private final static CallSite _FC_textContentSpeakerId = TypeSystemImpl.createCallSite(TextContent.class, "textContentSpeakerId");
  private final static MethodHandle _FH_textContentSpeakerId = _FC_textContentSpeakerId.dynamicInvoker();
  private final static CallSite _FC_textContentText = TypeSystemImpl.createCallSite(TextContent.class, "textContentText");
  private final static MethodHandle _FH_textContentText = _FC_textContentText.dynamicInvoker();
  private final static CallSite _FC_textContentType = TypeSystemImpl.createCallSite(TextContent.class, "textContentType");
  private final static MethodHandle _FH_textContentType = _FC_textContentType.dynamicInvoker();

   
  /** Never called.  Disable default constructor
   * @generated */
  @Deprecated
  @SuppressWarnings ("deprecation")
  protected TextContent() {/* intentionally empty block */}
    
  /** Internal - constructor used by generator 
   * @generated
   * @param casImpl the CAS this Feature Structure belongs to
   * @param type the type of this Feature Structure 
   */
  public TextContent(TypeImpl type, CASImpl casImpl) {
    super(type, casImpl);
    readObject();
  }
  
  /** @generated
   * @param jcas JCas to which this Feature Structure belongs 
   */
  public TextContent(JCas jcas) {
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
  //* Feature: textContentId

  /** getter for textContentId - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTextContentId() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_textContentId));
  }
    
  /** setter for textContentId - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTextContentId(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_textContentId), v);
  }    
    
   
    
  //*--------------*
  //* Feature: textContentSpeakerId

  /** getter for textContentSpeakerId - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTextContentSpeakerId() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_textContentSpeakerId));
  }
    
  /** setter for textContentSpeakerId - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTextContentSpeakerId(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_textContentSpeakerId), v);
  }    
    
   
    
  //*--------------*
  //* Feature: textContentText

  /** getter for textContentText - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTextContentText() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_textContentText));
  }
    
  /** setter for textContentText - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTextContentText(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_textContentText), v);
  }    
    
   
    
  //*--------------*
  //* Feature: textContentType

  /** getter for textContentType - gets 
   * @generated
   * @return value of the feature 
   */
  public String getTextContentType() { 
    return _getStringValueNc(wrapGetIntCatchException(_FH_textContentType));
  }
    
  /** setter for textContentType - sets  
   * @generated
   * @param v value to set into the feature 
   */
  public void setTextContentType(String v) {
    _setStringValueNfc(wrapGetIntCatchException(_FH_textContentType), v);
  }    
    
  }

    