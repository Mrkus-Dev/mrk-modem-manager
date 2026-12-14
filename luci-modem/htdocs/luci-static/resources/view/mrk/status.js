'use strict';
'require view';
'require rpc';

var info = rpc.declare({object:'system',method:'info',expect:{'':{}}});
return view.extend({
    load: function(){return info();},
    render: function(data){
        var mem=data.memory||{}, load=Array.isArray(data.load)?data.load.map(function(n){return (Number(n)/65536).toFixed(2);}).join(' / '):'—';
        function row(label,value){return E('tr',{},[E('td',{},[label]),E('td',{},[value==null?'—':String(value)])]);}
        return E('div',{},[E('h2',{},[_('MRK Network Status')]),E('p',{},[_('Read-only OpenWrt system overview; modem API is not integrated yet.')]),E('table',{'class':'table'},[
            row(_('Uptime (seconds)'),data.uptime),row(_('Load average'),load),row(_('RAM total (bytes)'),mem.total),row(_('RAM free (bytes)'),mem.free)
        ])]);
    },
    handleSave:null, handleSaveApply:null, handleReset:null
});
