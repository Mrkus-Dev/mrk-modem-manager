package id.mrkx.modemmanager;
import java.net.URI;

public final class PortalOrigin {
    private final String ip, scheme;
    public PortalOrigin(String host, boolean https) {
        ip=ModemClient.validate(host);
        scheme=https?"https":"http";
    }
    public String home(){return scheme+"://"+ip+"/";}
    public boolean allows(String url) {
        try {
            URI u=new URI(url);
            int port=u.getPort();
            return scheme.equalsIgnoreCase(u.getScheme()) && ip.equals(u.getHost())
                && u.getRawUserInfo()==null && (port==-1 || port==(scheme.equals("https")?443:80));
        } catch(Exception e){return false;}
    }
}
