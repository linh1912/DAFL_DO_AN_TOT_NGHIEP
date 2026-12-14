/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 99.63826895251458, "KoPercent": 0.3617310474854211};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9934998026921559, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.9998033818324813, 500, 1500, "GET /api/auth/me"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/products?categoryId={id}"], "isController": false}, {"data": [0.9351009101701623, 500, 1500, "GET /api/payments/status/{orderCode}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/products?search=a"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/orders/history"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/products?page=1&pageSize=20"], "isController": false}, {"data": [0.9998025276461295, 500, 1500, "GET /api/cart"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/categories"], "isController": false}, {"data": [0.9998022933965994, 500, 1500, "PUT /api/cart/items/{id} (quantity=2)"], "isController": false}, {"data": [0.9982199367088608, 500, 1500, "POST /api/orders/checkout"], "isController": false}, {"data": [1.0, 500, 1500, "DELETE /api/cart/items/{id} (don gio)"], "isController": false}, {"data": [1.0, 500, 1500, "GET /health"], "isController": false}, {"data": [1.0, 500, 1500, "POST /api/vouchers/apply (DAFL20)"], "isController": false}, {"data": [0.9566074950690335, 500, 1500, "GET /api/products/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/vouchers"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/notifications"], "isController": false}, {"data": [0.9935141509433962, 500, 1500, "POST /api/auth/login (thread user)"], "isController": false}, {"data": [1.0, 500, 1500, "POST /api/cart/items"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 45614, 165, 0.3617310474854211, 43.399504538079405, 2, 1651, 9.0, 200.0, 336.0, 510.9900000000016, 76.01927897178817, 6004.948977590986, 41.96584124888339], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["GET /api/auth/me", 2543, 0, 0.0, 11.963035784506467, 3, 629, 6.0, 22.0, 37.0, 93.67999999999984, 4.251228727138988, 1.710757331091812, 2.0824756971145812], "isController": false}, {"data": ["GET /api/products?categoryId={id}", 2539, 0, 0.0, 11.379283182355238, 3, 336, 6.0, 21.0, 35.0, 91.59999999999991, 4.2481281632994525, 15.05513389122433, 2.3962532547998494], "isController": false}, {"data": ["GET /api/payments/status/{orderCode}", 2527, 164, 6.489908982983775, 9.672734467748315, 2, 259, 5.0, 20.0, 29.0, 69.1599999999994, 4.244939920745443, 1.5918360656529429, 2.158154944611681], "isController": false}, {"data": ["GET /api/products?search=a", 2537, 0, 0.0, 11.064643279463944, 3, 422, 6.0, 21.0, 31.0, 82.0, 4.245755081685181, 29.094202547055584, 2.2332114625973576], "isController": false}, {"data": ["GET /api/orders/history", 2526, 0, 0.0, 13.801662707838489, 4, 306, 9.0, 26.0, 38.0, 80.73000000000002, 4.2442225814148085, 118.5490253073953, 2.108052618446742], "isController": false}, {"data": ["GET /api/products?page=1&pageSize=20", 2541, 0, 0.0, 10.81031090121997, 3, 295, 6.0, 22.0, 32.0, 77.0, 4.250905471305133, 29.1294957931134, 2.1819532040719025], "isController": false}, {"data": ["GET /api/cart", 2532, 0, 0.0, 10.759478672985766, 3, 559, 6.0, 19.0, 33.0, 72.0, 4.24444090554778, 2.7895593060875545, 2.0667152886622135], "isController": false}, {"data": ["GET /api/categories", 2543, 0, 0.0, 9.405426661423528, 2, 255, 5.0, 19.0, 30.0, 76.0, 4.251434838360213, 9.92278248406339, 2.0950320367474102], "isController": false}, {"data": ["PUT /api/cart/items/{id} (quantity=2)", 2529, 0, 0.0, 15.956109134045096, 4, 583, 9.0, 34.0, 49.0, 109.69999999999982, 4.241352939598036, 2.9366398771240303, 2.582953045128733], "isController": false}, {"data": ["POST /api/orders/checkout", 2528, 1, 0.03955696202531646, 38.712025316455694, 8, 733, 22.0, 73.0, 125.0, 287.97000000000025, 4.242749731471536, 2.6593660053453947, 4.264370993051826], "isController": false}, {"data": ["DELETE /api/cart/items/{id} (don gio)", 2525, 0, 0.0, 11.011881188118805, 3, 283, 6.0, 23.0, 35.69999999999982, 71.73999999999978, 4.244881765332849, 1.4757596762289984, 2.3363792461426214], "isController": false}, {"data": ["GET /health", 2544, 0, 0.0, 8.17138364779875, 2, 249, 4.0, 16.0, 29.0, 73.0, 4.246270325847836, 1.0196485847226069, 2.0501986840150623], "isController": false}, {"data": ["POST /api/vouchers/apply (DAFL20)", 2528, 0, 0.0, 9.347310126582292, 2, 242, 5.0, 19.0, 30.0, 68.71000000000004, 4.242721249186029, 1.8396174166392545, 2.3559084361846385], "isController": false}, {"data": ["GET /api/products/{id}", 2535, 0, 0.0, 341.3096646942796, 99, 1651, 322.0, 485.0, 557.1999999999998, 1051.8399999999992, 4.241620081352098, 5798.600257856723, 2.235174173093237], "isController": false}, {"data": ["GET /api/vouchers", 2534, 0, 0.0, 10.376479873717448, 3, 425, 5.0, 20.0, 34.0, 78.65000000000009, 4.244620103150634, 5.981432430514028, 2.0833827347271567], "isController": false}, {"data": ["GET /api/notifications", 2526, 0, 0.0, 9.498812351543936, 2, 469, 5.0, 19.0, 28.0, 66.0, 4.244415132700984, 0.8870164437480572, 2.104003319624959], "isController": false}, {"data": ["POST /api/auth/login (thread user)", 2544, 0, 0.0, 225.42531446540872, 130, 998, 209.0, 285.0, 333.0, 530.050000000002, 4.244265486814248, 3.2809487206517547, 2.4079065997786104], "isController": false}, {"data": ["POST /api/cart/items", 2533, 0, 0.0, 21.663639952625317, 5, 339, 13.0, 42.0, 67.29999999999973, 136.63999999999942, 4.2453628670696935, 2.8938117980611784, 2.448585809585503], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["400/Bad Request", 1, 0.6060606060606061, 0.002192309378699522], "isController": false}, {"data": ["404/Not Found", 164, 99.39393939393939, 0.3595387381067216], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 45614, 165, "404/Not Found", 164, "400/Bad Request", 1, "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["GET /api/payments/status/{orderCode}", 2527, 164, "404/Not Found", 164, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["POST /api/orders/checkout", 2528, 1, "400/Bad Request", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
