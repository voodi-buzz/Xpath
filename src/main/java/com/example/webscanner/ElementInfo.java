
package com.example.webscanner;

public class ElementInfo {
    private String tag;
    private String xpath;
    private String id;
    private String className;
    private String name;
    private String hrefOrSrc;
    private String text;

    public ElementInfo() {}

    public ElementInfo(String tag, String xpath, String id, String className, String name, String hrefOrSrc, String text) {
        this.tag = tag;
        this.xpath = xpath;
        this.id = id;
        this.className = className;
        this.name = name;
        this.hrefOrSrc = hrefOrSrc;
        this.text = text;
    }

    public String getTag() { return tag; }
    public String getXpath() { return xpath; }
    public String getId() { return id; }
    public String getClassName() { return className; }
    public String getName() { return name; }
    public String getHrefOrSrc() { return hrefOrSrc; }
    public String getText() { return text; }

    public void setTag(String v){tag=v;}
    public void setXpath(String v){xpath=v;}
    public void setId(String v){id=v;}
    public void setClassName(String v){className=v;}
    public void setName(String v){name=v;}
    public void setHrefOrSrc(String v){hrefOrSrc=v;}
    public void setText(String v){text=v;}
}
